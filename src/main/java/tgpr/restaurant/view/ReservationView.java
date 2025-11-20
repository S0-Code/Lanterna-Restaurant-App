package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.SimpleTheme;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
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
    private ComboBox<String> cboClient;
    private Panel calendarPanel;
    private Label lblMonth;
    private Label lblTable; // remplace cboTable
    private TerminalSize calendarCell = new TerminalSize(10, 2);

    // Internal state
    private final State state = new State();

    private static class State {
        int nbPersonnes = 1;
        int selectedServiceIndex = 0;
        int selectedTableIndex = 0; // conservé pour compatibilité interne, mais on utilise selectedTable
        List<Table> tables = new ArrayList<>();
        List<User> clients = new ArrayList<>();
        LocalDate currentMonth;
        LocalDate selectedDate;
        User loggedUser;
        Table selectedTable;

        LocalDate originalDate;
        int originalService;
        int originalNbPersons;
        Table originalTable;
        int originalClientId;

    }

    public ReservationView(ReservationController controller) {
        super((openFromEdit) ? "Editer une réservation" : "Réserver une table");
        this.controller = controller;
        setHints(List.of(Hint.CENTERED));

        state.loggedUser = controller.getLoggedUser();
        LocalDate now = controller.nowDate();
        state.currentMonth = now.withDayOfMonth(1);
        state.selectedDate = now;

        // Création UI
        setComponent(createRootPanel().setPreferredSize(new TerminalSize(70, 30)));

        // Pré-remplir si pendingReservation existe
        Reservation pending = Reservation.getPendingReservation();
        if (pending != null) {
            applyPendingReservation(pending);
        }

        // Rafraîchir tables, assignment de table et calendrier
        refreshTableAssignment(); // calcule la table disponible pour la date/service/nbPersonnes courants
        drawCalendar();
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

        if(openFromEdit){
            panel.addComponent(createEditReservationHeaderPanel());
            panel.addComponent(new EmptySpace());
        }


        // --- Formulaire ---
        panel.addComponent(createFormPanel());
        panel.addComponent(new EmptySpace());

        // --- Calendrier ---
        panel.addComponent(createCalendarContainer());

        // --- Footer ---
        panel.addComponent(new EmptySpace());
        if (openFromEdit) {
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

        // Table (maintenant lecture seule via lblTable)
        formPanel.addComponent(new Label("Table assignée :"));
        lblTable = new Label("");
        lblTable.setPreferredSize(new TerminalSize(25, 1));
        formPanel.addComponent(lblTable);

        formPanel.addComponent(new EmptySpace());
        formPanel.addComponent(new EmptySpace());

        return formPanel;
    }

    private Panel createCalendarContainer() {
        var container = new Panel(new LinearLayout(Direction.VERTICAL));

        // --- HEADER MONTH (centré) ---
        var header = new Panel(new LinearLayout(Direction.HORIZONTAL));

        Button btnPrev = new Button("Précédent", () -> changeMonth(-1));
        Button btnNext = new Button("Suivant", () -> changeMonth(1));

        lblMonth = new Label(getMonthTitle());

        header.addComponent(new EmptySpace(new TerminalSize(12,1)));
        header.addComponent(btnPrev);
        header.addComponent(new EmptySpace());
        header.addComponent(lblMonth);
        header.addComponent(new EmptySpace());
        header.addComponent(btnNext);

        container.addComponent(header);
        container.addComponent(new EmptySpace());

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
        calendarPanel.setPreferredSize(new TerminalSize(calendarCell.getColumns() * 7, calendarCell.getRows() * 6));
        container.addComponent(calendarPanel);

        return container;
    }

    private Panel createEditReservationHeaderPanel() {
        Reservation r = Reservation.getPendingReservation(); // on prend celle en cours

        Panel p = new Panel(new LinearLayout(Direction.VERTICAL));

        p.addComponent(new Label("Réservation à modifier :"));
        p.addComponent(new Label("Table: Table " + r.getTableId() + " (" + r.getTable().getCapacity() + "p)"));
        p.addComponent(new Label("Date actuelle: " + r.getReservationDate()));
        p.addComponent(new Label("Service actuel: " + (r.getServiceId()==1 ? "Midi" : "Soir")));

        p.addComponent(new EmptySpace());
        return p;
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
        var btnConfirm = new Button("Modifier la réservation", this::onConfirmReservation);
        var btnDelete = new Button("Supprimer la réservation", this::deleteReservation);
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
                refreshTableAssignment();
                drawCalendar();
            }
        } catch (NumberFormatException ignored) {}
    }

    private void onServiceChanged(int selectedIndex, int previousSelection, boolean changedByUser) {
        if (changedByUser) {
            state.selectedServiceIndex = selectedIndex;

            // Vérifier si la date sélectionnée est toujours valide
            boolean serviceExist = controller.doesServiceExist(
                    state.selectedServiceIndex,
                    state.selectedDate
            );
            if (!serviceExist) {
                state.selectedDate = null;
            }

            state.selectedServiceIndex = selectedIndex;
            drawCalendar();
            refreshTableAssignment();
        }
    }

    // --- Calendar & Tables ---


    /**
     Calcule et affiche la première table disponible pour l'état courant (nbPersonnes, service, date).
     Si aucune table, affiche message "Aucune table disponible".
     */
    private void refreshTableAssignment() {
        if (openFromEdit) {

            if (isOriginal(state.selectedDate)) {
                lblTable.setText("Table " + state.originalTable.getId() +
                        " (" + state.originalTable.getCapacity() + "p)");
                return;
            }
        }

        Table t = controller.findFirstAvailableTable(state.nbPersonnes, state.selectedServiceIndex, state.selectedDate);
        if (t != null) {
            state.selectedTable = t;
            lblTable.setText("Table " + t.getId() + " (" + t.getCapacity() + "p)");
        } else {
            state.selectedTable = null;
            lblTable.setText("Aucune table disponible");
        }
    }


    private void drawCalendar() {
        calendarPanel.removeAllComponents();
        LocalDate firstDay = state.currentMonth.withDayOfMonth(1);
        int shift = (firstDay.getDayOfWeek().getValue() + 6) % 7;
        for (int i = 0; i < shift; i++) {
            // remplit par des cellules vides de la même taille
            Panel emptyCell = new Panel();
            emptyCell.setPreferredSize(calendarCell);
            calendarPanel.addComponent(emptyCell);
        }

        int daysInMonth = state.currentMonth.lengthOfMonth();
        for (int d = 1; d <= daysInMonth; d++) {
            LocalDate date = state.currentMonth.withDayOfMonth(d);


            boolean serviceExist = controller.doesServiceExist(state.selectedServiceIndex, date);
            boolean isFuture = !controller.nowDate().isAfter(date);


            if (serviceExist && isFuture) {
                var btnDay = new Button(String.format(" %2d ", d), () -> {
                    selectDate(date);
                    refreshTableAssignment();
                });
                btnDay.setPreferredSize(calendarCell);

                if (date.equals(state.selectedDate)) {
                    btnDay.setTheme(new SimpleTheme(TextColor.ANSI.BLACK, TextColor.ANSI.GREEN));
                }

                Table t = controller.findFirstAvailableTable(state.nbPersonnes, state.selectedServiceIndex, state.currentMonth.withDayOfMonth(d));
                if (t == null && !isOriginal(state.currentMonth.withDayOfMonth(d))) {
                    state.selectedTable = t;
                    btnDay.setTheme(new SimpleTheme(TextColor.ANSI.BLACK, TextColor.ANSI.RED));
                    btnDay.setEnabled(false);
                }

                calendarPanel.addComponent(btnDay);

            } else {
                var lblDay = new Label(String.format(" %2d ", d));
                lblDay.setPreferredSize(calendarCell);
                calendarPanel.addComponent(lblDay);
            }
        }

        lblMonth.setText(getMonthTitle());
    }

    private boolean isOriginal(LocalDate date){
        boolean sameDate = date != null && date.equals(state.originalDate);
        boolean sameService = state.selectedServiceIndex == state.originalService;
        boolean sameNb = state.nbPersonnes == state.originalNbPersons;

        return (sameDate && sameService && sameNb);
    }

    private void changeMonth(int delta) {
        state.currentMonth = state.currentMonth.plusMonths(delta);
        drawCalendar();
    }

    private void selectDate(LocalDate date) {
        state.selectedDate = date;
        drawCalendar();
        refreshTableAssignment();
    }

    private String getMonthTitle() {
        return state.currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + state.currentMonth.getYear();
    }

    // --- Confirm Reservation ---
    private boolean notChanged() {
        return (
                state.selectedDate != null &&
                state.selectedDate.equals(state.originalDate) &&
                state.selectedServiceIndex == state.originalService &&
                state.nbPersonnes == state.originalNbPersons &&
                state.selectedTable == state.originalTable &&
                state.clients.get(cboClient.getSelectedIndex()).getId() == state.originalClientId
        );
    }

    private void onConfirmReservation() {
        if (openFromEdit && notChanged()) {
            // rien n'a changé
            controller.exit();
            return;
        }

        // vérifier que nb personnes est un entier
        String txt = txtNombrePersonnes.getText().trim();
        int nb;
        try {
            nb = Integer.parseInt(txt);
        } catch (NumberFormatException e) {
            MessageDialog.showMessageDialog(getTextGUI(),
                    "Erreur",
                    "Nombre de personnes invalide",
                    MessageDialogButton.OK);
            return;
        }

        // verification table auto assignée
        if (state.selectedTable == null) {
            // afficher message d'erreur simple
            MessageDialog.showMessageDialog(getTextGUI(), "Aucune table", "Aucune table disponible pour ce jour/service.", MessageDialogButton.OK);
            return;
        }
        if (state.selectedServiceIndex < 0 || state.selectedDate == null) {
            // afficher message d'erreur
            MessageDialog.showMessageDialog(getTextGUI(), "Erreur", "Veillez séléctionner une date valide.", MessageDialogButton.OK);
            return;
        }

        Reservation r =  Reservation.getPendingReservation();

        Table selectedTable = state.selectedTable;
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
            ReservationController.saveReservation();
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
        state.originalNbPersons = state.nbPersonnes;
        txtNombrePersonnes.setText(String.valueOf(state.nbPersonnes));

        // Service
        state.selectedServiceIndex = pending.getServiceId() == Service.getIdByDate("soir",
                pending.getReservationDate().getDayOfWeek().toString()) ? 1 : 0;
        cboService.setSelectedIndex(state.selectedServiceIndex);
        state.originalService = state.selectedServiceIndex;

        // Tables - on charge la liste
        state.tables = controller.getTablesByCapacity(state.nbPersonnes);

        // Clients
        if (cboClient != null) {
            for (int i = 0; i < state.clients.size(); i++) {
                if (state.clients.get(i).getId() == pending.getClientId()) {
                    cboClient.setSelectedIndex(i);
                    break;
                }
            }
            state.originalClientId = pending.getClientId();
        }

        // Date et mois
        state.selectedDate = pending.getReservationDate();
        state.originalDate = state.selectedDate;
        state.currentMonth = pending.getReservationDate().withDayOfMonth(1);

        // calcul de la table correspondant à la pending
        Table pendingTable = null;
        for (Table t : state.tables) {
            if (t.getId() == pending.getTableId()) {
                pendingTable = t;
                break;
            }
        }
        state.selectedTable = pendingTable;
        state.originalTable = state.selectedTable;

        if (pendingTable != null) {
            lblTable.setText("Table " + pendingTable.getId() + " (" + pendingTable.getCapacity() + "p)");
        } else {
            // laisser la selection automatique s'en charger
            lblTable.setText("Aucune table disponible");
        }

        drawCalendar();
    }
}
