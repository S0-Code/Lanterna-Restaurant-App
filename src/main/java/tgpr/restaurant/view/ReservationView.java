package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;
import tgpr.restaurant.controller.ReservationController;
import tgpr.restaurant.model.Reservation;
import tgpr.restaurant.model.Table;
import tgpr.restaurant.model.User;
import tgpr.restaurant.model.Service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReservationView extends DialogWindow {

    private final ReservationController controller;

    private static boolean openFromEdit = false;
    public static void openFromEditTrue(){openFromEdit = true;}
    public static void openFromEditFalse(){openFromEdit = false;}


    // UI Components
    private final TextBox txtNombrePersonnes = new TextBox("1");
    private ComboBox<String> cboService;
    private ComboBox<String> cboTable;
    private ComboBox<String> cboClient;
    private Panel calendarPanel;
    private Label lblMonth;
    private TerminalSize calendarCell = new TerminalSize(8, 2);

    // Internal state
    private final State state = new State();

    private static class State {
        int nbPersonnes = 1;
        int selectedServiceIndex = 0;
        int selectedTableIndex = 0;
        List<Table> tables = new ArrayList<>();
        List<User> clients = new ArrayList<>();
        LocalDate currentMonth;
        LocalDate selectedDate;
        User loggedUser;
    }

    public ReservationView(ReservationController controller) {
        super("Réserver une table");
        this.controller = controller;
        setHints(List.of(Hint.CENTERED));

        state.loggedUser = controller.getLoggedUser();
        LocalDate now = controller.nowDate();
        state.currentMonth = now.withDayOfMonth(1);
        state.selectedDate = now;

        // Création UI
        setComponent(createRootPanel().setPreferredSize(new TerminalSize(60,30)));

        // Pré-remplir si pendingReservation existe
        Reservation pending = Reservation.getPendingReservation();
        if (pending != null) {
            applyPendingReservation(pending);
        }

        // Rafraîchir tables et calendrier
        refreshTables();
    }

    // --- UI Creation ---

    private Panel createRootPanel() {
        var panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new EmptySpace());

        // --- Menu utilisateur ---
        MenuBar menuBar = new MenuBar().addTo(panel);
        var menuUser = new Menu("Utilisateur");
        menuBar.add(menuUser);
        if (state.loggedUser == null) {
            menuUser.add(new MenuItem("Login", controller::login));
        } else {
            menuUser.add(new MenuItem("Logout", controller::logout));
        }
        menuUser.add(new MenuItem("Exit", controller::exit));
        panel.addComponent(new EmptySpace());

        // --- Message invité ---
        if (state.loggedUser == null) {
            panel.addComponent(new Label(
                    "Reservation en tant qu'invité.\nVous pourrez confirmer votre réservation après vous être connecté."
            ));
            panel.addComponent(new EmptySpace());
        }

        // --- Formulaire ---
        panel.addComponent(createFormPanel());
        panel.addComponent(new EmptySpace());

        // --- Calendrier ---
        panel.addComponent(createCalendarContainer());

        // --- Footer ---
        panel.addComponent(new EmptySpace());
        if (openFromEdit == true) {
            panel.addComponent(createEditReservationFooterPanel());
        } else {
            panel.addComponent(createNewReservationFooterPanel());
        }

        return panel;
    }

    private Panel createFormPanel() {
        var formPanel = new Panel(new GridLayout(2));
        ((GridLayout) formPanel.getLayoutManager()).setHorizontalSpacing(1);

        // Client (employé ou boss)
        if (state.loggedUser != null && (state.loggedUser.getRole() == User.Role.Employee
                || state.loggedUser.getRole() == User.Role.Boss)) {
            formPanel.addComponent(new Label("Client :"));
            state.clients = controller.getClients();
            cboClient = new ComboBox<>(state.clients.stream()
                    .map(controller::formatClient).toList());
            formPanel.addComponent(cboClient);
        }

        // Nombre de personnes
        formPanel.addComponent(new Label("Nombre de personnes :"));
        txtNombrePersonnes.setPreferredSize(new TerminalSize(10, 1));
        txtNombrePersonnes.setTextChangeListener(this::onNbPersonnesChanged);
        formPanel.addComponent(txtNombrePersonnes);
        formPanel.addComponent(new EmptySpace());
        formPanel.addComponent(new EmptySpace());

        // Service
        formPanel.addComponent(new Label("Service :"));
        cboService = new ComboBox<>("Midi", "Soir");
        cboService.setPreferredSize(new TerminalSize(10, 1));
        cboService.addListener(this::onServiceChanged);
        formPanel.addComponent(cboService);
        formPanel.addComponent(new EmptySpace());
        formPanel.addComponent(new EmptySpace());


        // Table
        formPanel.addComponent(new Label("Table assignée :"));
        cboTable = new ComboBox<>();
        cboTable.setPreferredSize(new TerminalSize(15, 1));
        cboTable.addListener(this::onTableChanged);
        formPanel.addComponent(cboTable);
        formPanel.addComponent(new EmptySpace());
        formPanel.addComponent(new EmptySpace());

        return formPanel;
    }

    private Panel createCalendarContainer() {
        var container = new Panel(new LinearLayout(Direction.VERTICAL));

        // Header mois
        var header = new Panel(new GridLayout(3));
        lblMonth = new Label(getMonthTitle());
        var btnPrev = new Button("Précédent", () -> changeMonth(-1));
        var btnNext = new Button("Suivant", () -> changeMonth(1));
        header.addComponent(btnPrev);
        header.addComponent(lblMonth);
        header.addComponent(btnNext);
        container.addComponent(header);

        // Jours de la semaine
        var daysName = new Panel(new GridLayout(7));
        String[] days = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (String day : days) {

            Label l = new Label(day);
            l.setPreferredSize(calendarCell);
            daysName.addComponent(l);
        }
        container.addComponent(daysName);

        // Grille calendrier
        calendarPanel = new Panel(new GridLayout(7));
        container.addComponent(calendarPanel);

        return container;
    }

    private Panel createNewReservationFooterPanel() {
        var footPanel = new Panel(new GridLayout(2));
        var btnAbort = new Button("Annuler", controller::exit);
        var btnConfirm = new Button("Confirmer ma réservation", this::onConfirmReservation);
        footPanel.addComponent(btnAbort);
        footPanel.addComponent(btnConfirm);
        return footPanel;
    }

    private Panel createEditReservationFooterPanel() {
        var footPanel = new Panel(new GridLayout(3));
        var btnAbort = new Button("Annuler", controller::exit);
        var btnConfirm = new Button("Modifier ma réservation", this::onConfirmReservation);
        var btnDelete = new Button("Supprimer ma réservation", this::deleteReservation);
        footPanel.addComponent(btnAbort);
        footPanel.addComponent(btnConfirm);
        footPanel.addComponent(btnDelete);
        return footPanel;
    }

    // --- Listeners ---

    private void onNbPersonnesChanged(String newText, boolean changedByUser) {
        if (!changedByUser) return;
        try {
            if (!newText.isBlank()) {
                state.nbPersonnes = Integer.parseInt(newText);
                refreshTables();
            }
        } catch (NumberFormatException ignored) {}
    }

    private void onServiceChanged(int selectedIndex, int previousSelection, boolean changedByUser) {
        if (changedByUser) {
            state.selectedServiceIndex = selectedIndex;
            drawCalendar();
        }
    }

    private void onTableChanged(int selectedIndex, int previousSelection, boolean changedByUser) {
        if (changedByUser) {
            state.selectedTableIndex = selectedIndex;
            drawCalendar();
        }
    }

    // --- Calendar & Tables ---

    private void refreshTables() {
        state.tables = controller.getTablesByCapacity(state.nbPersonnes);
        cboTable.clearItems();
        for (Table t : state.tables) {
            cboTable.addItem("Table " + t.getId() + " (" + t.getCapacity() + "p)");
        }
        if (!state.tables.isEmpty()) cboTable.setSelectedIndex(0);
        drawCalendar();
    }

    private void drawCalendar() {
        calendarPanel.removeAllComponents();
        LocalDate firstDay = state.currentMonth.withDayOfMonth(1);
        int shift = (firstDay.getDayOfWeek().getValue() + 6) % 7;
        for (int i = 0; i < shift; i++) calendarPanel.addComponent(new EmptySpace());

        int daysInMonth = state.currentMonth.lengthOfMonth();
        for (int d = 1; d <= daysInMonth; d++) {
            LocalDate date = state.currentMonth.withDayOfMonth(d);
            Table selectedTable = (state.selectedTableIndex >= 0 && state.selectedTableIndex < state.tables.size())
                    ? state.tables.get(state.selectedTableIndex) : null;

            boolean tableAvailable = selectedTable != null &&
                    controller.isTableAvailable(selectedTable.getId(), state.selectedServiceIndex, date);
            boolean serviceExist = controller.doesServiceExist(state.selectedServiceIndex, date);
            boolean isFuture = !controller.nowDate().isAfter(date);

            if (tableAvailable && serviceExist && isFuture) {
                var btnDay = new Button(String.format(" %2d ", d), () -> selectDate(date));
                btnDay.setPreferredSize(calendarCell);
                if (date.equals(state.selectedDate)) btnDay.setLabel(String.format("[%2d]", d));
                calendarPanel.addComponent(btnDay);
            } else {
                var lblDay = new Label(String.format(" %2d ", d));
                lblDay.setPreferredSize(calendarCell);
                calendarPanel.addComponent(lblDay);
            }
        }

        lblMonth.setText(getMonthTitle());
    }

    private void changeMonth(int delta) {
        state.currentMonth = state.currentMonth.plusMonths(delta);
        drawCalendar();
    }

    private void selectDate(LocalDate date) {
        state.selectedDate = date;
        drawCalendar();
    }

    private String getMonthTitle() {
        return state.currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + state.currentMonth.getYear();
    }

    // --- Confirm Reservation ---

    private void onConfirmReservation() {
        if (state.selectedTableIndex < 0 || state.selectedServiceIndex < 0 || state.selectedDate == null) return;

        Reservation r =  (Reservation.getPendingReservation() == null) ? null : Reservation.getPendingReservation() ;

        Table selectedTable = state.tables.get(state.selectedTableIndex);
        int nbPersonnes = state.nbPersonnes;

        boolean connectedAsEmployeeOrBoss = state.loggedUser != null &&
                (state.loggedUser.getRole() == User.Role.Employee || state.loggedUser.getRole() == User.Role.Boss);

        User client = connectedAsEmployeeOrBoss ? state.clients.get(cboClient.getSelectedIndex()) : state.loggedUser;
        int userId = client != null ? client.getId() : 0;
        Integer employeeId = connectedAsEmployeeOrBoss ? state.loggedUser.getId() : null;

        controller.addReservation(
                r,
                nbPersonnes,
                userId,
                selectedTable.getId(),
                state.selectedServiceIndex,
                employeeId,
                state.selectedDate
        );

        if (state.loggedUser == null) {
            showPreBooking(state.selectedDate, nbPersonnes, state.selectedServiceIndex, selectedTable);
        } else {
            controller.saveReservation();
        }
    }

    // --- Delete Reservation ---
    private void deleteReservation() {
        controller.deleteReservation();
    }

    private void showPreBooking(LocalDate date, int nbPersonne, int service, Table table) {
        BasicWindow popup = new BasicWindow("Réservation préparée");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Réservation préparée :"));
        panel.addComponent(new Label("Date : " + date));
        panel.addComponent(new Label("Nombre de personnes : " + nbPersonne));
        panel.addComponent(new Label("Service : " + (service == 1 ? "Soir" : "Midi")));
        panel.addComponent(new Label("Table : Table " + table.getId() + " (" + table.getCapacity() + "p)"));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Label("Vous allez être redirigé vers la page de connexion pour confirmer votre réservation."));

        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("OK", () -> {
            this.close();
            controller.navigateToLogin();
        }));
        panel.addComponent(new EmptySpace());
        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(List.of(Hint.CENTERED));
        getTextGUI().addWindowAndWait(popup);
    }

    // --- Pending Reservation Helper ---
    private void applyPendingReservation(Reservation pending) {
        // Nombre de personnes
        state.nbPersonnes = pending.getNumberOfPeople();
        txtNombrePersonnes.setText(String.valueOf(state.nbPersonnes));

        // Service
        state.selectedServiceIndex = pending.getServiceId() == Service.getIdByDate("soir",
                pending.getReservationDate().getDayOfWeek().toString()) ? 1 : 0;
        cboService.setSelectedIndex(state.selectedServiceIndex);

        // Tables
        refreshTables(); // recharge tables selon nbPersonnes
        for (int i = 0; i < state.tables.size(); i++) {
            if (state.tables.get(i).getId() == pending.getTableId()) {
                cboTable.setSelectedIndex(i);
                state.selectedTableIndex = i;
                break;
            }
        }

        // Clients
        if (cboClient != null) {
            for (int i = 0; i < state.clients.size(); i++) {
                if (state.clients.get(i).getId() == pending.getClientId()) {
                    cboClient.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Date et mois
        state.selectedDate = pending.getReservationDate();
        state.currentMonth = pending.getReservationDate().withDayOfMonth(1);
        drawCalendar();
    }
}