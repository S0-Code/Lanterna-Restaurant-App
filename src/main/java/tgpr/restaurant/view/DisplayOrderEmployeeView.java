package tgpr.restaurant.view;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import tgpr.restaurant.controller.DisplayOrderEmployeeController;
import tgpr.restaurant.model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Collections;
import java.util.regex.Pattern;

public class DisplayOrderEmployeeView extends BasicWindow {
    private final Panel panel;
    private final Table<String> reservationsTable;
    private final Table<String> commandesTable;
    private final TextBox filterClientBox;
    private final CheckBox showAllReservations;
    private final CheckBox showAllOrders;
    private final Menu menuFile;
    private final Menu menuNavigate;

    public DisplayOrderEmployeeView(DisplayOrderEmployeeController controller) {
        // Fond et layout général
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 32));

        panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.setPreferredSize(new TerminalSize(90, 28));
        panel.withBorder(Borders.singleLine("RestaurantApp"));
        setTitle(getTitleWithUser());



// Menu "Utilisateur"
        MenuBar menuBar = new MenuBar().addTo(panel);
        menuFile = new Menu("Utilisateur");
        menuBar.add(menuFile);
        com.googlecode.lanterna.gui2.menu.MenuItem menuLogout = new com.googlecode.lanterna.gui2.menu.MenuItem("Logout", controller::logout);
        menuFile.add(menuLogout);
        com.googlecode.lanterna.gui2.menu.MenuItem menuExit = new com.googlecode.lanterna.gui2.menu.MenuItem("Exit", controller::exit);
        menuFile.add(menuExit);


// Menu "Navigation"
        menuNavigate = new Menu("Navigation");
        menuBar.add(menuNavigate);
        com.googlecode.lanterna.gui2.menu.MenuItem reserverTable = new com.googlecode.lanterna.gui2.menu.MenuItem("Reserver une table", controller::getReservationView);
        menuNavigate.add(reserverTable);
        com.googlecode.lanterna.gui2.menu.MenuItem voirLaCarte = new com.googlecode.lanterna.gui2.menu.MenuItem("Voir la carte", controller::getMenuView);
        menuNavigate.add(voirLaCarte);
        com.googlecode.lanterna.gui2.menu.MenuItem voirLePanier = new com.googlecode.lanterna.gui2.menu.MenuItem("Voir le panier", controller::getPanierView);
        menuNavigate.add(voirLePanier);
        com.googlecode.lanterna.gui2.menu.MenuItem voirLesTables = new MenuItem("Voir les tables", controller::getTableView);
        menuNavigate.add(voirLesTables);

        // Champ filtre client
        panel.addComponent(new Label("Filtrer par nom de client:"));
        filterClientBox = new TextBox();
        filterClientBox.setPreferredSize(new TerminalSize(40, 1));
        panel.addComponent(filterClientBox);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // — Réservations —
        panel.addComponent(new Label("RESERVATIONS")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        showAllReservations = new CheckBox("Afficher toutes les réservations (y compris passées et avec commande)");
        panel.addComponent(showAllReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        reservationsTable = new Table<>("Client", "Table", "Service", "Date", "Pers.", "En ligne");
        reservationsTable.setPreferredSize(new TerminalSize(85, 6));
        panel.addComponent(reservationsTable);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        Button btnCreerReservation = new Button("Nouvelle réservation", controller::getReservationView);
        Panel boutonPanel = new Panel(new LinearLayout(Direction.HORIZONTAL));
        boutonPanel.addComponent(btnCreerReservation);
        boutonPanel.setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Beginning));
        panel.addComponent(boutonPanel);

        // — Commandes —
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        panel.addComponent(new Label("COMMANDES")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        showAllOrders = new CheckBox("Afficher aussi les commandes terminées (payées)");
        panel.addComponent(showAllOrders);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        commandesTable = new Table<>("Client", "Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement");
        commandesTable.setPreferredSize(new TerminalSize(85, 7));
        panel.addComponent(commandesTable);

        // — Bas de page : bouton nouvelle commande —
        Button btnNouvelleCommande = new Button("Nouvelle commande", controller::getCreateOrderView);
        Panel footer = new Panel(new LinearLayout(Direction.HORIZONTAL))
                .setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center));
        footer.addComponent(btnNouvelleCommande);
        panel.addComponent(new EmptySpace(new TerminalSize(0,1)));
        panel.addComponent(footer);

        // Ajout panel central
        background.addComponent(panel, BorderLayout.Location.CENTER);
        setComponent(background);
        this.setHints(java.util.Collections.singletonList(Window.Hint.CENTERED));

        // Listeners : filtrage à l'appui sur Entrée/text update
        filterClientBox.setTextChangeListener((text, changedByUser) -> {
            loadDataForClient(controller, text);
        });



        showAllReservations.addListener(cb -> loadDataForClient(controller, filterClientBox.getText()));
        showAllOrders.addListener(cb -> loadDataForClient(controller, filterClientBox.getText()));
    }

    private String getTitleWithUser() {
        return "Restaurant : " +
                Security.getLoggedUser().getFirstName() + " - " +
                Security.getLoggedUser().getLastName() + " - " +
                Security.getLoggedUser().getRole() +
                " // date : " + Global.getFormattedTime();
    }

    // Affiche uniquement les résultats pour le client dont le nom/prénom contient "clientName"
    private void loadDataForClient(DisplayOrderEmployeeController controller, String clientName) {
        reservationsTable.getTableModel().clear();
        commandesTable.getTableModel().clear();

        boolean showAllRes = showAllReservations.isChecked();
        boolean showAllCmd = showAllOrders.isChecked();

        List<Reservation> reservations = controller.getReservationsForClient(clientName, showAllRes);
        if (reservations == null) reservations = Collections.emptyList();

        for (Reservation r : reservations) {
            String clientFull = r.getClient().getLastName() + ", " + r.getClient().getFirstName();
            String enLigne = r.getOnline() ? "Oui" : "Non";
            String serviceNom = (r.getService() != null && r.getService().getName() != null)
                    ? r.getService().getName() : "-";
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
        }

        List<Order> orders = controller.getOrdersForClient(clientName, showAllCmd);
        if (orders == null) orders = Collections.emptyList();

        for (Order o : orders) {
            String clientFull = o.getClient().getLastName() + ", " + o.getClient().getFirstName();
            String tableAffichage = (o.getTable() != null && o.getTable().getCapacity() != 0)
                    ? "table " + o.getTableId() + " (" + o.getTable().getCapacity() + " pers.)"
                    : (o.getTableId() != null ? "table " + o.getTableId() : "-");
            String serviceNom = (o.getService() != null && o.getService().getName() != null)
                    ? o.getService().getName() : "-";
            commandesTable.getTableModel().addRow(
                    clientFull,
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
