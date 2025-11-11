package tgpr.restaurant.view;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.dialogs.ListSelectDialog;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import tgpr.restaurant.controller.DisplayOrderBossController;
import tgpr.restaurant.model.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class DisplayOrderBossView extends BasicWindow {
    private final Table<String> reservationsTable;
    private final Table<String> commandesTable;
    private final Menu menuFile;
    private final Menu menuNavigate;
    private final TextBox filterClientBox;
    private final CheckBox showAllReservations;
    private final CheckBox showAllOrders;
    private List<Reservation> displayedReservations = Collections.emptyList();
    private List<Order> displayedOrders = Collections.emptyList();

    public DisplayOrderBossView(DisplayOrderBossController controller) {
        // Layout et barres menu identiques
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(110, 35));

        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.setPreferredSize(new TerminalSize(90, 28));
        panel.withBorder(Borders.singleLine("RestaurantApp"));
        setTitle(getTitleWithUser());

        // Menus
        MenuBar menuBar = new MenuBar().addTo(panel);
        menuFile = new Menu("Utilisateur");
        menuBar.add(menuFile);
        menuFile.add(new MenuItem("Logout", controller::logout));
        menuFile.add(new MenuItem("Exit", controller::exit));
        menuNavigate = new Menu("Navigation");
        menuBar.add(menuNavigate);
        menuNavigate.add(new MenuItem("Reserver une table", controller::getReservationView));
        menuNavigate.add(new MenuItem("Enregistrer une commande", controller::getCreateOrderView));
        menuNavigate.add(new MenuItem("Enregistrer un client", controller::getRegisterView));
        menuNavigate.add(new MenuItem("Voir les tables", controller::getTableAvailability));

        // Filtre client
        panel.addComponent(new Label("Filtrer par nom de client:"));
        filterClientBox = new TextBox();
        filterClientBox.setPreferredSize(new TerminalSize(40, 1));
        panel.addComponent(filterClientBox);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // ---------- TABLE DE RESERVATION / SUPPRESSION POSSIBLE POUR PASSEES ----------
        panel.addComponent(new Label("RESERVATIONS").setForegroundColor(TextColor.ANSI.BLUE).addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        showAllReservations = new CheckBox("Afficher toutes les réservations (y compris passées et avec commande)");
        panel.addComponent(showAllReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        reservationsTable = new Table<>("Client", "Table", "Service", "Date", "Pers.", "En ligne") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    if (selectedIndex < 0 || displayedReservations == null ||
                            selectedIndex >= displayedReservations.size()) return Result.UNHANDLED;
                    Reservation selected = displayedReservations.get(selectedIndex);

                    LocalDate today = java.time.LocalDate.now();

                    if (!selected.getReservationDate().isBefore(today)) {
                        controller.editReservation(selected); // <-- Ouvre l'édition de la résa future/présente
                    } else {
                        // Ici, comportement boss : suppression réservation passée (déjà correct dans ton code)
                        MessageDialogButton confirm = MessageDialog.showMessageDialog(
                                DisplayOrderBossView.this.getTextGUI(),
                                "Suppression",
                                "Voulez-vous vraiment supprimer cette réservation passée ?",
                                MessageDialogButton.Yes, MessageDialogButton.No
                        );
                        if (confirm == MessageDialogButton.Yes) {
                            controller.deleteReservation(selected.getId());
                            loadDataForClient(controller, filterClientBox.getText());
                        }
                    }
                    return Result.HANDLED;
                }
                return super.handleKeyStroke(keyStroke);
            }
        };

        reservationsTable.setPreferredSize(new TerminalSize(105, 9));
        panel.addComponent(reservationsTable);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        Button btnCreerReservation = new Button("Nouvelle réservation", controller::getReservationView);
        Panel boutonPanel = new Panel(new LinearLayout(Direction.HORIZONTAL));
        boutonPanel.addComponent(btnCreerReservation);
        boutonPanel.setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Beginning));
        panel.addComponent(boutonPanel);

        // ---------- TABLE COMMANDE : identique employé ----------
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        panel.addComponent(new Label("COMMANDES").setForegroundColor(TextColor.ANSI.BLUE).addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        showAllOrders = new CheckBox("Afficher aussi les commandes terminées (payées)");
        panel.addComponent(showAllOrders);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        commandesTable = new Table<>("Client", "Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    if (selectedIndex < 0 || displayedOrders == null ||
                            selectedIndex >= displayedOrders.size()) return Result.UNHANDLED;
                    Order selected = displayedOrders.get(selectedIndex);

                    // Choix des actions selon l'état de paiement
                    String[] actions;
                    if (selected.getPaymentMethod() != null) {
                        // Commande déjà payée : on ne propose que "Voir les détails"
                        actions = new String[] { "Voir les détails" };
                    } else {
                        // Commande non payée : toutes les actions standards
                        actions = new String[] {
                                "Éditer la commande",
                                "Enregistrer le paiement",
                                "Voir les détails",
                                "Annuler la commande"
                        };
                    }

                    // Affiche le menu d'action contextuel pour la commande
                    String result = ListSelectDialog.showDialog(
                            (WindowBasedTextGUI) this.getTextGUI(),
                            "Action sur la commande",
                            "Que voulez-vous faire avec cette commande ?",
                            actions
                    );
                    int choix = -1;
                    if (result != null) {
                        for (int i = 0; i < actions.length; i++) {
                            if (actions[i].equals(result)) {
                                choix = i;
                                break;
                            }
                        }
                    }

                    // Traite l’action choisie par l'utilisateur
                    if (actions.length == 1 && choix == 0) {
                        // Cas où la commande est payée : seul "Voir les détails" est proposé
                        afficherDetailsCommande(selected);
                    } else if (choix == 0) {
                        // Éditer la commande (cas impayé)
                        controller.navigateToEditOrder(selected.getId());
                    } else if (choix == 1) {
                        // Enregistrer le paiement
                        controller.navigateToPayOrder(selected.getId());
                    } else if (choix == 2) {
                        // Voir les détails (option complète)
                        afficherDetailsCommande(selected);
                    } else if (choix == 3) {
                        // Annuler la commande (ouvre l'édition pour suppression ou modif)
                        controller.navigateToEditOrder(selected.getId());
                    }
                    return Result.HANDLED;
                }
                return super.handleKeyStroke(keyStroke);
            }

            /**
             * Affiche les détails complets de la commande dans une boîte de dialogue.
             */
            private void afficherDetailsCommande(Order selected) {
                StringBuilder details = new StringBuilder();
                details.append("Détails de la commande:\n\n");
                details.append("Client: ")
                        .append(selected.getClient().getFirstName()).append(" ")
                        .append(selected.getClient().getLastName()).append("\n");
                details.append("Date: ").append(selected.getOrderDate()).append("\n");
                details.append("Table: ").append(selected.getTable() != null ?
                        "Table " + selected.getTableId() + " (" + selected.getTable().getCapacity() + "p)" : "-").append("\n");
                details.append("Service: ").append(selected.getService() != null ?
                        selected.getService().getName() : "-").append("\n");
                details.append("Personnes effectives: ").append(selected.getEffectivePeopleCount()).append("\n");
                details.append("Type: ").append(selected.getTakeAway() ? "À emporter" : "Sur place").append("\n");
                details.append("En ligne: ").append(selected.getOnline() ? "Oui" : "Non").append("\n");
                details.append("\nArticles:\n");
                double sousTotal = 0.0;
                for (OrderItem item : selected.getOrderItems()) {
                    Product p = item.getProduct();
                    double totalItem = item.getQuantity() * item.getPrice();
                    sousTotal += totalItem;
                    details.append("- ").append(p != null ? p.getName() : "Inconnu")
                            .append(" x").append(item.getQuantity())
                            .append(" = ").append(String.format("%.2f", totalItem)).append(" €\n");
                }
                details.append("\nSous-total: ").append(String.format("%.2f", sousTotal)).append(" €\n");
                double remise = selected.getDiscount() != null ? selected.getDiscount() : 0.0;
                if (remise > 0)
                    details.append("Remise: -").append(String.format("%.2f", remise)).append(" €\n");
                double total = sousTotal - remise;
                details.append("Montant total: ").append(String.format("%.2f", total)).append(" €\n");
                details.append("Paiement: ").append(selected.getPaymentMethod() != null ?
                        selected.getPaymentMethod().name() : "En cours");

                // Affiche la boîte de dialogue avec les détails
                MessageDialog.showMessageDialog(
                        (WindowBasedTextGUI) getTextGUI(),
                        "Détails de la commande",
                        details.toString(),
                        MessageDialogButton.OK
                );
            }

        };

        commandesTable.setPreferredSize(new TerminalSize(105, 15));
        panel.addComponent(commandesTable);

        // --- Bas de page : bouton nouvelle commande ---
        Button btnNouvelleCommande = new Button("Nouvelle commande", controller::getCreateOrderView);
        Panel footer = new Panel(new LinearLayout(Direction.HORIZONTAL));
        footer.addComponent(btnNouvelleCommande);
        panel.addComponent(new EmptySpace(new TerminalSize(0,1)));
        panel.addComponent(footer);

        // Ajout panel central/layout
        background.addComponent(panel, BorderLayout.Location.CENTER);
        setComponent(background);
        this.setHints(java.util.Collections.singletonList(Window.Hint.CENTERED));

        // Listeners de filtrage/checkbox toujours ok
        filterClientBox.setTextChangeListener((text, changedByUser) -> loadDataForClient(controller, text));
        showAllReservations.addListener(cb -> loadDataForClient(controller, filterClientBox.getText()));
        showAllOrders.addListener(cb -> loadDataForClient(controller, filterClientBox.getText()));
        loadDataForClient(controller, "");
    }

    private String getTitleWithUser() {
        return "Restaurant : " +
                Security.getLoggedUser().getFirstName() + " - " +
                Security.getLoggedUser().getLastName() + " - " +
                Security.getLoggedUser().getRole() +
                " // date : " + Global.getFormattedTime();
    }

    private void loadDataForClient(DisplayOrderBossController controller, String clientName) {
        reservationsTable.getTableModel().clear();
        commandesTable.getTableModel().clear();
        boolean showAllRes = showAllReservations.isChecked();
        boolean showAllCmd = showAllOrders.isChecked();
        String searchName = (clientName == null) ? "" : clientName.trim();

        List<Reservation> reservations = controller.getReservationsForClient(searchName, showAllRes);
        if (reservations == null) reservations = Collections.emptyList();
        displayedReservations = new ArrayList<>();
        for (Reservation r : reservations) {
            String clientFull = r.getClient().getLastName() + ", " + r.getClient().getFirstName();
            String enLigne = r.getOnline() ? "Oui" : "Non";
            String serviceNom = (r.getService() != null && r.getService().getName() != null) ? r.getService().getName() : "-";
            String tableAffichage = (r.getTable() != null)
                    ? "table " + r.getTableId() + " (" + r.getTable().getCapacity() + " pers.)" : "-";
            reservationsTable.getTableModel().addRow(
                    clientFull,
                    tableAffichage,
                    serviceNom,
                    r.getReservationDate() != null ? r.getReservationDate().toString() : "-",
                    String.valueOf(r.getNumberOfPeople()),
                    enLigne
            );
            displayedReservations.add(r);
        }

        List<Order> orders = controller.getOrdersForClient(searchName, showAllCmd);
        if (orders == null) orders = Collections.emptyList();
        displayedOrders = new ArrayList<>();
        for (Order o : orders) {
            String clientFull = o.getClient().getLastName() + ", " + o.getClient().getFirstName();
            String tableAffichage = (o.getTable() != null && o.getTable().getCapacity() != 0)
                    ? "table " + o.getTableId() + " (" + o.getTable().getCapacity() + " pers.)"
                    : (o.getTableId() != null ? "table " + o.getTableId() : "-");
            String serviceNom = (o.getService() != null && o.getService().getName() != null)
                    ? o.getService().getName() : "-";

            // --- Correctif : calcul du montant ---
            double sousTotal = 0.0;
            List<OrderItem> items = o.getOrderItems();
            if (items != null) {
                for (OrderItem item : items) {
                    sousTotal += item.getQuantity() * item.getPrice();
                }
            }
            double remise = o.getDiscount() != null ? o.getDiscount() : 0.0;
            double total = sousTotal - remise;
            String montantAffichage = String.format("%.2f €", total);

            commandesTable.getTableModel().addRow(
                    clientFull,
                    o.getOrderDate() != null ? o.getOrderDate().toString() : "-",
                    tableAffichage,
                    serviceNom,
                    String.valueOf(o.getEffectivePeopleCount()),
                    o.getTakeAway() ? "À emporter" : "Sur place",
                    o.getOnline() ? "oui" : "non",
                    montantAffichage, // <--- ici le montant total correct
                    o.getPaymentMethod() != null ? o.getPaymentMethod().name() : "-"
            );
            displayedOrders.add(o);
        }

    }
}
