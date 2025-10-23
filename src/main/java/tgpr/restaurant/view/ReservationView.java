package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.SimpleTheme;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.ReservationController;
import tgpr.restaurant.controller.ReservationController.*;
import tgpr.restaurant.model.Table;

import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

public class ReservationView extends DialogWindow {

    private final ReservationController controller;

    private TextBox txtNombrePersonnes;
    private ComboBox<String> cboService;
    private ComboBox<String> cboTable;

    // --- Calendrier ---
    private Panel calendarPanel;
    private LocalDate currentMonth;
    private Label lblMonth;
    private LocalDate selectedDate;

    public ReservationView(ReservationController controller) {
        super("Réserver une table");

        this.controller = controller;
        setHints(List.of(Window.Hint.EXPANDED));

        currentMonth = LocalDate.now().withDayOfMonth(1);
        selectedDate = LocalDate.now();

        var root = createPanel();
        setComponent(root);

        refresh();
    }

    private Panel createPanel() {
        var panel = new Panel(new LinearLayout(Direction.VERTICAL));

        // --- Sous-panneau pour les champs (labels + inputs) ---
        var formPanel = new Panel(new GridLayout(2));
        ((GridLayout) formPanel.getLayoutManager()).setHorizontalSpacing(1);

        // Nombre de personnes
        formPanel.addComponent(new Label("Nombre de personnes :"));
        txtNombrePersonnes = new TextBox("1");
        txtNombrePersonnes.setPreferredSize(new TerminalSize(10, 1));
        formPanel.addComponent(txtNombrePersonnes);

        // Service
        formPanel.addComponent(new Label("Service :"));
        cboService = new ComboBox<>("Midi", "Soir");
        cboService.setPreferredSize(new TerminalSize(10, 1));
        formPanel.addComponent(cboService);

        // Table
        formPanel.addComponent(new Label("Table assignée :"));
        cboTable = new ComboBox<>();
        cboTable.setPreferredSize(new TerminalSize(15, 1));
        formPanel.addComponent(cboTable);

        // Ajout de formPanel
        panel.addComponent(formPanel);

        panel.addComponent(new EmptySpace());

        // --- Section calendrier ---

        var calendarContainer = new Panel(new GridLayout(1));
        var header = new Panel(new GridLayout(3));
        header.setLayoutData(GridLayout.createHorizontallyFilledLayoutData(1));
        ((GridLayout) header.getLayoutManager()).setHorizontalSpacing(3);

        lblMonth = new Label(getMonthTitle());
        lblMonth.setLayoutData(GridLayout.createLayoutData(
                GridLayout.Alignment.CENTER, GridLayout.Alignment.CENTER, true, false
        ));


        var btnPrev = new Button("précédent", () -> changeMonth(-1));
        var btnNext = new Button("suivant", () -> changeMonth(1));

        header.addComponent(btnPrev);
        header.addComponent(lblMonth);
        header.addComponent(btnNext);
        calendarContainer.addComponent(header);

        var daysGrid = new GridLayout(7);
        daysGrid.setHorizontalSpacing(2);
        daysGrid.setVerticalSpacing(1);

        var daysName = new Panel(daysGrid);
        String[] days = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

        for (String day : days) {
            var lbl = new Label(day);
            lbl.setPreferredSize(new TerminalSize(8, 2));
            daysName.addComponent(lbl);
        }

        daysName.setPreferredSize(new TerminalSize(80, 2));
        calendarContainer.addComponent(daysName);

        var grid = new GridLayout(7);
        grid.setHorizontalSpacing(2);
        grid.setVerticalSpacing(1);

        calendarPanel = new Panel(grid);
        calendarPanel.setPreferredSize(new TerminalSize(80, 20));

        calendarContainer.addComponent(calendarPanel);

        panel.addComponent(calendarContainer);

        return panel;
    }



    private void refresh() {
        // Recharge la liste des tables
        List<Table> tables = Table.getAll();
        cboTable.clearItems();
        for (Table t : tables) cboTable.addItem("Table "+t.getId()+" ("+t.getCapacity()+"p)");
        if (!tables.isEmpty()) cboTable.setSelectedIndex(0);

        // Recharge le calendrier
        drawCalendar();
    }

    private void drawCalendar() {
        calendarPanel.removeAllComponents();

        LocalDate firstDay = currentMonth.withDayOfMonth(1);
        int shift = (firstDay.getDayOfWeek().getValue() + 6) % 7; // lundi = 0
        for (int i = 0; i < shift; i++) {
            calendarPanel.addComponent(new EmptySpace());
        }

        int days = currentMonth.lengthOfMonth();
        for (int d = 1; d <= days; d++) {
            LocalDate date = currentMonth.withDayOfMonth(d);
            boolean tableAvailable = ReservationController.isTableAvailable(
                    cboTable.getSelectedIndex()+1,
                    cboService.getSelectedItem(),
                    date
            );

            // Si la table est disponible → bouton vert et cliquable
            if (tableAvailable) {
                // Si la table est disponible → bouton
                var btnDay = new Button(String.format(" %2d ", d), () -> selectDate(date));
                btnDay.setPreferredSize(new TerminalSize(8, 2));

                // Met en évidence la date sélectionnée
                if (date.equals(selectedDate)) {
                    btnDay.setLabel(String.format("[%2d]", d));
                }

                calendarPanel.addComponent(btnDay);

            } else {
                // Si la table n’est pas disponible → pas de bouton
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
        drawCalendar(); // redessine pour mettre à jour la sélection
    }

    private String getMonthTitle() {
        return currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + currentMonth.getYear();
    }
}
