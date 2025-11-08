package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuBar;
import com.googlecode.lanterna.gui2.menu.MenuItem;
import tgpr.framework.Controller;
import tgpr.restaurant.controller.LoginController;
import tgpr.restaurant.controller.ReservationController;
import tgpr.restaurant.model.Global;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.Table;
import tgpr.restaurant.model.User;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReservationView extends DialogWindow {

    private final ReservationController controller;

    private final TextBox txtNombrePersonnes = new TextBox("1");
    private ComboBox<String> cboService;
    private ComboBox<String> cboTable;
    private ComboBox<String> cboClient;
    private List<Table> currentTables = new ArrayList<>();
    private List<User> clientList = new ArrayList<>();
    private User user = Security.getLoggedUser();

    // --- Calendrier ---
    private Panel calendarPanel;
    private LocalDate currentMonth;
    private Label lblMonth;
    private LocalDate selectedDate;

    public ReservationView(ReservationController controller) {
        super("Réserver une table");
        this.controller = controller;
        setHints(List.of(Hint.EXPANDED));

        currentMonth = LocalDate.from(Global.getTime()).withDayOfMonth(1);
        selectedDate = currentMonth.withDayOfMonth(LocalDate.now().getDayOfMonth()+1);

        var root = createPanel();
        setComponent(root);

        refresh();
    }

    private Panel createPanel() {
        var panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new EmptySpace());

        // --- Menu utilisateur ---
        MenuBar menuBar = new MenuBar().addTo(panel);
        var menuFile = new Menu("Utilisateur");
        menuBar.add(menuFile);
        if (user == null) {
            menuFile.add(new MenuItem("Login", controller::login));
        } else {
            menuFile.add(new MenuItem("Logout", controller::logout));
        }
        menuFile.add(new MenuItem("Exit", controller::exit));
        panel.addComponent(new EmptySpace());

        //---
        if (user == null){
            panel.addComponent(new Label("Reservation en tant qu'invité.\nVous pourrez confirmer votre réservation après vous être connecté."));
            panel.addComponent(new EmptySpace());
        }

        // --- Formulaire haut ---
        var formPanel = new Panel(new GridLayout(2));
        ((GridLayout) formPanel.getLayoutManager()).setHorizontalSpacing(1);

        if (user != null && (user.getRole() == User.Role.Employee || user.getRole() == User.Role.Boss) ){
            formPanel.addComponent(new Label("Client :"));
            cboClient = new ComboBox<>(controller.getClients().stream()
                    .map(controller::formatClient).toList());
            formPanel.addComponent(cboClient);
        }

        // Nombre de personnes
        formPanel.addComponent(new Label("Nombre de personnes :"));
        txtNombrePersonnes.setPreferredSize(new TerminalSize(10, 1));
        formPanel.addComponent(txtNombrePersonnes);

        txtNombrePersonnes.setTextChangeListener((newText, changedByUser) -> {
            try {
                if (!newText.isBlank()) {
                    Integer.parseInt(newText);
                    refresh();
                }
            } catch (NumberFormatException ignored) {}
        });

        // Service
        formPanel.addComponent(new Label("Service :"));
        cboService = new ComboBox<>("Midi", "Soir");
        cboService.setPreferredSize(new TerminalSize(10, 1));
        formPanel.addComponent(cboService);
        cboService.addListener(new ComboBox.Listener() {
            @Override
            public void onSelectionChanged(int selectedIndex, int previousSelection, boolean changedByUser) {
                if (changedByUser) drawCalendar();
            }
        });

        // Table
        formPanel.addComponent(new Label("Table assignée :"));
        cboTable = new ComboBox<>();
        cboTable.setPreferredSize(new TerminalSize(15, 1));
        formPanel.addComponent(cboTable);
        cboTable.addListener(new ComboBox.Listener() {
            @Override
            public void onSelectionChanged(int selectedIndex, int previousSelection, boolean changedByUser) {
                if (changedByUser) drawCalendar();
            }
        });

        panel.addComponent(formPanel);
        panel.addComponent(new EmptySpace());

        // --- Section calendrier ---
        var calendarContainer = new Panel(new LinearLayout(Direction.VERTICAL));

        // Header du calendrier
        var header = new Panel(new GridLayout(3));
        lblMonth = new Label(getMonthTitle());
        var btnPrev = new Button("Précédent", () -> changeMonth(-1));
        var btnNext = new Button("Suivant", () -> changeMonth(1));

        header.addComponent(btnPrev);
        header.addComponent(lblMonth);
        header.addComponent(btnNext);
        calendarContainer.addComponent(header);

        // Jours de la semaine
        var daysName = new Panel(new GridLayout(7));
        String[] days = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (String day : days) daysName.addComponent(new Label(day));
        calendarContainer.addComponent(daysName);

        // Grille du calendrier
        calendarPanel = new Panel(new GridLayout(7));
        calendarContainer.addComponent(calendarPanel);

        panel.addComponent(calendarContainer);

        // --- Boutons bas ---
        var footPanel = new Panel(new GridLayout(2));
        var btnAbort = new Button("Annuler", controller::exit);
        var btnConfirm = new Button("Confirmer ma réservation", () -> {

            if (cboTable.getSelectedIndex() < 0 || cboService.getSelectedIndex() < 0) return;
            if (selectedDate == null) return;
            clientList = controller.getClients();

            var selectedTable = currentTables.get(cboTable.getSelectedIndex());
            boolean connectedAsEmployeeOrBoss = false;
            if (user != null){
                connectedAsEmployeeOrBoss = (user.getRole() == User.Role.Employee) || (user.getRole() == User.Role.Boss);
            }
            User selectedClient = User.guest();
            if (connectedAsEmployeeOrBoss){
                selectedClient = clientList.get(cboClient.getSelectedIndex());
            }
            var serviceIndex = cboService.getSelectedIndex(); // 0 = midi, 1 = soir
            var nbPersonne = Integer.parseInt(txtNombrePersonnes.getText());
            var userId = (user != null) ?  (connectedAsEmployeeOrBoss) ?  selectedClient.getId() : user.getId() : 0;
            var employeeId = (user != null && connectedAsEmployeeOrBoss) ? user.getId() : null ;

            controller.addReservation(
                    nbPersonne,
                    userId,
                    selectedTable.getId(),
                    serviceIndex,
                    employeeId,
                    selectedDate
            );

            if (user == null) {
                showPreBooking(selectedDate, nbPersonne, serviceIndex, selectedTable);
            } else {
                controller.saveReservation();
            }

        });


        footPanel.addComponent(btnAbort);
        footPanel.addComponent(btnConfirm);
        panel.addComponent(new EmptySpace());
        panel.addComponent(footPanel);

        return panel;
    }

    private void refresh() {
        int nb = 1;
        try {
            nb = Integer.parseInt(txtNombrePersonnes.getText());
        } catch (NumberFormatException ignored) {}

        currentTables = Table.getByCapacity(nb);

        cboTable.clearItems();
        for (Table t : currentTables)
            cboTable.addItem("Table " + t.getId() + " (" + t.getCapacity() + "p)");

        if (!currentTables.isEmpty())
            cboTable.setSelectedIndex(0);

        drawCalendar();
    }

    private void drawCalendar() {
        calendarPanel.removeAllComponents();

        LocalDate firstDay = currentMonth.withDayOfMonth(1);
        int shift = (firstDay.getDayOfWeek().getValue() + 6) % 7;
        for (int i = 0; i < shift; i++)
            calendarPanel.addComponent(new EmptySpace());

        int days = currentMonth.lengthOfMonth();
        for (int d = 1; d <= days; d++) {
            LocalDate date = currentMonth.withDayOfMonth(d);
            Table selectedTable = (cboTable.getSelectedIndex() >= 0 && cboTable.getSelectedIndex() < currentTables.size())
                    ? currentTables.get(cboTable.getSelectedIndex())
                    : null;

            boolean tableAvailable = false;
            boolean serviceExist = false;

            if (selectedTable != null && cboService.getSelectedItem() != null) {
                tableAvailable = ReservationController.isTableAvailable(
                        selectedTable.getId(),
                        cboService.getSelectedIndex(),
                        date
                );

                serviceExist = ReservationController.serviceExist(
                        cboService.getSelectedIndex(),
                        date
                );
            }

            if (tableAvailable && serviceExist && !Global.getTime().isAfter(date.atStartOfDay())) {
                var btnDay = new Button(String.format(" %2d ", d), () -> selectDate(date));
                btnDay.setPreferredSize(new TerminalSize(8, 2));
                if (date.equals(selectedDate))
                    btnDay.setLabel(String.format("[%2d]", d));
                calendarPanel.addComponent(btnDay);
            } else {
                var lblDay = new Label(String.format(" %2d ", d));
                lblDay.setPreferredSize(new TerminalSize(8, 2));
                calendarPanel.addComponent(lblDay);
            }
        }

        lblMonth.setText(getMonthTitle());
    }

    private void changeMonth(int delta) {
        currentMonth = currentMonth.plusMonths(delta);
        drawCalendar();
    }

    private void selectDate(LocalDate date) {
        selectedDate = date;
        drawCalendar();
    }

    private String getMonthTitle() {
        return currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + currentMonth.getYear();
    }

    private void showPreBooking(LocalDate date, int nbPersonne, int service, Table table) {
        BasicWindow popup = new BasicWindow("Réservation préparée");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Réservation préparée :"));
        panel.addComponent(new Label("Date : " + date));
        panel.addComponent(new Label("Nombre de personnes : " + nbPersonne));
        String moment = (service == 1) ? "Midi" : "Soir";
        panel.addComponent(new Label("Service : " + moment));
        panel.addComponent(new Label("Table : Table " + table.getId() + " (" + table.getCapacity() + "p)"));
        panel.addComponent(new EmptySpace());

        panel.addComponent(new Label("Vous allez être redirigé vers la page de connexion pour confirmer votre réservation.")); // Sous-total, réduction, total

        // Boutons
        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("OK", () -> {
            this.close();
            Controller.navigateTo(new LoginController());
        }));
        panel.addComponent(new EmptySpace());
        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(List.of(Hint.CENTERED));

        WindowBasedTextGUI gui = this.getTextGUI();
        gui.addWindowAndWait(popup);
    }
}
