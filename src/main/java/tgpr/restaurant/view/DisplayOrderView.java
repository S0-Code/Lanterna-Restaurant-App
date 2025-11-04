package tgpr.restaurant.view;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import tgpr.restaurant.controller.DisplayOrderController;
import tgpr.restaurant.model.Global;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.Reservation;
import tgpr.restaurant.model.Security;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;


import java.time.LocalDate;
import java.util.List;
import java.util.Collections;


public class DisplayOrderView extends BasicWindow {
    private final Panel panel;
    private final Table<String> reservationsTable;
    private final Table<String> commandesTable;
    private final Menu menuFile;
    private final Menu menuNavigate;
    private CheckBox showAllReservations;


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
        panel.addComponent(showAllReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        reservationsTable = new Table<>("Table", "Service", "Date", "Pers.", "En ligne");
        reservationsTable.setPreferredSize(new TerminalSize(70, 6));
        panel.addComponent(reservationsTable);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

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


        CheckBox showAllOrders = new CheckBox("Afficher aussi les commandes terminées (payées)");
        panel.addComponent(showAllOrders);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        showAllReservations.addListener(checkbox -> loadData(controller));

        commandesTable = new Table<>("Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement");
        commandesTable.setPreferredSize(new TerminalSize(70, 6));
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
        return "Restaurant :" + Security.getLoggedUser().getFirstName() + " - " + Security.getLoggedUser().getLastName() + " - " + Security.getLoggedUser().getRole() + "//" + " " + Global.getTime();
    }

    private void loadData(DisplayOrderController controller) {
        // Nettoyage
        reservationsTable.getTableModel().clear();
        commandesTable.getTableModel().clear();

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
            }
        }



        List<Order> orders = controller.getClientOrders();
        if (orders == null) orders = Collections.emptyList();
        for (Order o : orders) {
            commandesTable.getTableModel().addRow(
                    o.getOrderDate() != null ? o.getOrderDate().toString() : "-",
                    o.getTableId() != null ? String.valueOf(o.getTableId()) : "-",
                    String.valueOf(o.getServiceId()),
                    String.valueOf(o.getEffectivePeopleCount()),
                    o.getTakeAway() ? "À emporter" : "Sur place",
                    String.valueOf(o.getOnline()),
                    o.getDiscount() != null ? o.getDiscount().toString() : "-",
                    o.getPaymentMethod() != null ? o.getPaymentMethod().name() : "-"
            );
        }
    }
}