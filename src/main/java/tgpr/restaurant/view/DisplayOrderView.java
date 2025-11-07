package tgpr.restaurant.view;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import tgpr.restaurant.controller.DisplayOrderController;
import tgpr.restaurant.model.*;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;


public class DisplayOrderView extends BasicWindow {
    private final Panel panel;
    private final Table<String> reservationsTable;
    private final Table<String> commandesTable;
    private final List<Integer> displayedReservationIndexes = new ArrayList<>();
    private final Menu menuFile;
    private final Menu menuNavigate;
    private CheckBox showAllReservations;
    private CheckBox showAllOrders;



    public DisplayOrderView(DisplayOrderController controller) {


        // === Fond et layout ===
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 30));

        panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.setPreferredSize(new TerminalSize(80, 22));
        panel.withBorder(Borders.singleLine("RestaurantApp"));
        setTitle(getTitleWithUser());


        MenuBar menuBar = new MenuBar().addTo(panel);
        menuFile = new Menu("Utilisateur");
        menuBar.add(menuFile);
        MenuItem menuLogout = new MenuItem("Logout", controller::logout);
        menuFile.add(menuLogout);
        MenuItem menuExit = new MenuItem("Exit", controller::exit);
        menuFile.add(menuExit);

        menuNavigate = new Menu("Navigation");
        menuBar.add(menuNavigate);
        MenuItem reserverTable = new MenuItem("Reserver une table", controller::getReservationView);
        menuNavigate.add(reserverTable);
        MenuItem voirLaCarte = new MenuItem("Voir la carte", controller::getMenuView);
        menuNavigate.add(voirLaCarte);
        MenuItem voirLePanier = new MenuItem("Voir le panier", controller::getPanierView);
        menuNavigate.add(voirLePanier);
        MenuItem voirLesTables = new MenuItem("Voir les tables", controller::getTableView);
        menuNavigate.add(voirLesTables);



        // --- Section RÉSERVATIONS ---
        panel.addComponent(new Label("RESERVATIONS")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        showAllReservations = new CheckBox("Afficher toutes les réservations (y compris passées et avec commande)");
        showAllReservations.addListener(checkbox -> loadData(controller));
        panel.addComponent(showAllReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        reservationsTable = new Table<>("Table", "Service", "Date", "Pers.", "En ligne") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    if (selectedIndex < 0) return Result.UNHANDLED;

                    List<Reservation> reservations = controller.getClientReservations();
                    if (reservations == null || selectedIndex >= reservations.size()) return Result.UNHANDLED;

                    System.out.println(selectedIndex);
                    System.out.println(displayedReservationIndexes);
                    Reservation selected = Reservation.getByKey(displayedReservationIndexes.get(selectedIndex));
                    LocalDate today = Global.getTime().toLocalDate();
                    User.Role userRole = controller.getCurrentUserRole();

                    if (!selected.getReservationDate().isBefore(today)) {
                        controller.EditResevation(selected);
                    } else {
                        if (userRole == User.Role.Boss) { // adapte à ton enum exact
                            controller.EditResevation(selected);
                        } else {
                            MessageDialog.showMessageDialog(
                                    DisplayOrderView.this.getTextGUI(),
                                    "Erreur",
                                    "Impossible d'éditer une réservation passée.\n"
                                            + "Date de la réservation : " + selected.getReservationDate() + "\n"
                                            + "Date système actuelle : " + today + "\n\n"
                                            + "Seuls les patrons peuvent modifier des réservations passées.",
                                    MessageDialogButton.OK
                            );
                        }
                    }
                    return Result.HANDLED;
                }
                return super.handleKeyStroke(keyStroke);
            }
        };
        panel.addComponent(reservationsTable);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // Donne le focus à la CheckBox par défaut
        showAllReservations.takeFocus();

        Button btnCreer = new Button("Nouvelle réservation", controller::getReservationView);
        Panel boutonPanel = new Panel(new LinearLayout(Direction.HORIZONTAL));
        boutonPanel.addComponent(btnCreer);
        boutonPanel.setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Beginning));
        panel.addComponent(boutonPanel);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));


        // --- Section COMMANDES ---
        panel.addComponent(new Label("COMMANDES")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));


        showAllOrders = new CheckBox("Afficher aussi les commandes terminées (payées)");
        showAllOrders.addListener(checkbox -> loadData(controller));
        panel.addComponent(showAllOrders);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));


        commandesTable = new Table<>("Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    if (selectedIndex < 0) return Result.UNHANDLED;
                    List<Order> orders = controller.getClientOrders();
                    if (orders == null || selectedIndex >= orders.size()) return Result.UNHANDLED;
                    Order selected = orders.get(selectedIndex);

                    // ----- Construction du détail -----
                    StringBuilder details = new StringBuilder();
                    details.append("Détails de la commande:\n\n");

                    details.append("Client: ")
                            .append(selected.getClient().getFirstName())
                            .append(" ")
                            .append(selected.getClient().getLastName())
                            .append("\n");
                    details.append("Date: ").append(selected.getOrderDate()).append("\n");
                    details.append("Table: ").append(selected.getTable() != null ?
                            "Table " + selected.getTableId() + " (" + selected.getTable().getCapacity() + "p)" : "-").append("\n");
                    details.append("Service: ").append(selected.getService() != null ? selected.getService().getName() : "-").append("\n");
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

                    MessageDialog.showMessageDialog(
                            DisplayOrderView.this.getTextGUI(),
                            "Détails de la commande",
                            details.toString(),
                            MessageDialogButton.OK
                    );
                    return Result.HANDLED;
                }
                return super.handleKeyStroke(keyStroke);
            }
        };
        commandesTable.setPreferredSize(new TerminalSize(90, 12));
        panel.addComponent(commandesTable);


        // --- Ajout du panneau principal ---
        background.addComponent(panel, BorderLayout.Location.CENTER);
        setComponent(background);
        this.setHints(java.util.Collections.singletonList(Window.Hint.CENTERED));

        // Chargement des données (depuis controller)
        loadData(controller);

        // Option : bouton retour
        Panel footer = new Panel(new LinearLayout(Direction.HORIZONTAL))
                .setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center));
        new Button("Retour", controller::backToHome).addTo(footer);
        panel.addComponent(new EmptySpace(new TerminalSize(0,1)));
        panel.addComponent(footer);
    }

    private String getTitleWithUser() {
        return "Restaurant :" + Security.getLoggedUser().getFirstName() + " - " + Security.getLoggedUser().getLastName() + " - " + Security.getLoggedUser().getRole() + "//" + " " + "date : " + Global.getFormattedTime();
    }

    private void loadData(DisplayOrderController controller) {
        // Nettoyage
        reservationsTable.getTableModel().clear();
        commandesTable.getTableModel().clear();
        displayedReservationIndexes.clear();

        List<Reservation> reservations = controller.getClientReservations();
        if (reservations == null) reservations = Collections.emptyList();
        LocalDate aujourdhui = Global.getTime().toLocalDate();
        boolean afficherToutes = showAllReservations.isChecked();

        for (Reservation r : reservations) {
            // Filtre : on n'affiche que les réservations à venir SAUF si afficherToutes = true
            if (afficherToutes || !r.getReservationDate().isBefore(aujourdhui)) {
                String enLigne = r.getOnline() ? "oui" : "non";
                String serviceNom = (r.getService() != null && r.getService().getName() != null)
                        ? r.getService().getName()
                        : "-";
                String tableAffichage = (r.getTable() != null)
                        ? "table " + r.getTableId() + " (" + r.getTable().getCapacity() + " pers.)"
                        : "-";
                reservationsTable.getTableModel().addRow(
                        tableAffichage,
                        serviceNom,
                        r.getReservationDate() != null ? r.getReservationDate().toString() : "-",
                        String.valueOf(r.getNumberOfPeople()),
                        enLigne
                );
                displayedReservationIndexes.add(r.getId());
            }
        }



        List<Order> orders = controller.getClientOrders();
        if (orders == null) orders = Collections.emptyList();
        boolean afficherToutesCommandes = showAllOrders.isChecked();
        for (Order o : orders) {
            // Filtre selon statut paiement : afficher tout ou seulement non payées
            if (afficherToutesCommandes || o.getPaymentMethod() == null) {
                String tableAffichage = (o.getTable() != null && o.getTable().getCapacity() != 0)
                        ? "table " + o.getTableId() + " (" + o.getTable().getCapacity() + " pers.)"
                        : (o.getTableId() != null ? "table " + o.getTableId() : "-");
                String serviceNom = (o.getService() != null && o.getService().getName() != null)
                        ? o.getService().getName()
                        : "-";
                commandesTable.getTableModel().addRow(
                        o.getOrderDate() != null ? o.getOrderDate().toString() : "-",
                        tableAffichage,
                        serviceNom,
                        String.valueOf(o.getEffectivePeopleCount()),
                        o.getTakeAway() ? "À emporter" : "Sur place",
                        o.getOnline() ? "oui" : "non",
                        o.getDiscount() != null ? o.getDiscount().toString() : "-",
                        o.getPaymentMethod() != null ? o.getPaymentMethod().name() : "-"
                );
            }
        }

    }
}