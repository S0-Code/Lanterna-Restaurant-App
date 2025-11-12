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

public class DisplayOrderView extends BasicWindow {
    // Tables d'affichage
    private final Table<String> reservationsTable;
    private final Table<String> commandesTable;

    // Menus (utilisateur, navigation, etc.)
    private final Menu menuFile;
    private final Menu menuNavigate;

    // Interfaces de filtrage et d'options
    private CheckBox showAllReservations;
    private CheckBox showAllOrders;

    // IMPORTANT : Listes synchronisées avec l'affichage des tables
    private List<Reservation> displayedReservations = Collections.emptyList();
    private List<Order> displayedOrders = Collections.emptyList();

    public DisplayOrderView(DisplayOrderController controller) {
        // --- Layout principal ---
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 30));

        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.setPreferredSize(new TerminalSize(80, 22));
        panel.withBorder(Borders.singleLine("RestaurantApp"));
        setTitle(getTitleWithUser());

        // --- MenuBar ---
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

        // Checkbox d'affichage des réservations (future/toutes)
        showAllReservations = new CheckBox("Afficher toutes les réservations (y compris passées et avec commande)");
        showAllReservations.addListener(cb -> loadData(controller));
        panel.addComponent(showAllReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // Table de réservations avec synchronisation sélection/affichage
        reservationsTable = new Table<>("Table", "Service", "Date", "Pers.", "En ligne") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    if (selectedIndex < 0 || displayedReservations == null ||
                            selectedIndex >= displayedReservations.size()) return Result.UNHANDLED;
                    Reservation selected = displayedReservations.get(selectedIndex);

                    LocalDate today = Global.getTime().toLocalDate();
                    User user = Security.getLoggedUser();
                    User.Role userRole = (user == null) ? null : user.getRole();

                    if (!selected.getReservationDate().isBefore(today)) {
                        controller.editReservation(selected);
                    } else {
                        if (userRole == User.Role.Boss) {
                            controller.editReservation(selected);
                        } else {
                            MessageDialog.showMessageDialog(
                                    DisplayOrderView.this.getTextGUI(),
                                    "Erreur",
                                    "Impossible d'éditer une réservation passée.\n" +
                                            "Seuls les patrons peuvent modifier des réservations passées.",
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

        // Bouton "Nouvelle réservation"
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
        showAllOrders.addListener(cb -> loadData(controller));
        panel.addComponent(showAllOrders);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // Table des commandes, synchronisée avec la liste affichée
        commandesTable = new Table<>("Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement") {
            @Override
            public synchronized Result handleKeyStroke(KeyStroke keyStroke) {
                if (keyStroke.getKeyType() == KeyType.Enter) {
                    int selectedIndex = getSelectedRow();
                    // --- SYNCHRONISATION avec affichage filtré ---
                    if (selectedIndex < 0 || displayedOrders == null
                            || selectedIndex >= displayedOrders.size()) return Result.UNHANDLED;
                    Order selected = displayedOrders.get(selectedIndex);

                    // Affiche le détail complet de la commande sélectionnée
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

        // --- Ajout panel principal ---
        background.addComponent(panel, BorderLayout.Location.CENTER);
        setComponent(background);
        this.setHints(java.util.Collections.singletonList(Window.Hint.CENTERED));

        // Chargement initial des données
        loadData(controller);

        // Bas de page : bouton 'Retour'
        Panel footer = new Panel(new LinearLayout(Direction.HORIZONTAL))
                .setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center));
        new Button("Retour", controller::backToHome).addTo(footer);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        panel.addComponent(footer);
    }

    private String getTitleWithUser() {
        return "Restaurant :" + Security.getLoggedUser().getFirstName() + " - "
                + Security.getLoggedUser().getLastName() + " - "
                + Security.getLoggedUser().getRole() + "// date : "
                + Global.getFormattedTime();
    }

    // charge l'affichage synchronisé (table ↔ liste filtrée)
    private void loadData(DisplayOrderController controller) {
        reservationsTable.getTableModel().clear();
        commandesTable.getTableModel().clear();

        // ---- AFFICHAGE synchrone réservations ----
        List<Reservation> reservations = controller.getClientReservations();
        if (reservations == null) reservations = Collections.emptyList();
        LocalDate aujourdhui = Global.getTime().toLocalDate();
        boolean afficherToutes = showAllReservations.isChecked();

        // Garde la vraie liste filtrée pour l'affichage et la sélection
        displayedReservations = new ArrayList<>();
        for (Reservation r : reservations) {
            if (afficherToutes || !r.getReservationDate().isBefore(aujourdhui)) {
                displayedReservations.add(r);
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
            }
        }

        // ---- AFFICHAGE synchrone commandes ----
        List<Order> orders = controller.getClientOrders();
        if (orders == null) orders = Collections.emptyList();
        boolean afficherToutesCommandes = showAllOrders.isChecked();

        displayedOrders = new ArrayList<>();
        for (Order o : orders) {
            if (afficherToutesCommandes || o.getPaymentMethod() == null) {
                displayedOrders.add(o);

                // --- Calcul du montant réel ---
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
                        montantAffichage,
                        o.getPaymentMethod() != null ? o.getPaymentMethod().name() : "-"
                );
            }
        }

    }
}
