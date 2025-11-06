package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.DisplayTablesAvailabilityController;
import tgpr.restaurant.model.Table;

import java.util.List;

public class DisplayTablesAvailabilityView extends DialogWindow {
    DisplayTablesAvailabilityController controller;
    public DisplayTablesAvailabilityView(DisplayTablesAvailabilityController controller) {
        super("Voir les tables");
        this.controller = controller;

        setHints(List.of(Hint.CENTERED));
        setCloseWindowWithEscape(true);
        var root = createPanel();
        setComponent(root);

    }
    private Panel createPanel(){
        var panel = new Panel();

        ObjectTable<Table> tablesTable = new ObjectTable<>(
                new ColumnSpec<>("Id", Table::getId),
                new ColumnSpec<>("Capacité", Table::getCapacity),
                new ColumnSpec<>("Emplacement", Table::getLocation)
                );
        tablesTable.addTo(panel);

        var tables = controller.getAvailableTables();
        tablesTable.add(tables);
        new EmptySpace().addTo(panel);
        Button close = new Button("Fermer", controller::close);
        close.centerCenter().addTo(panel);


        return panel;
    }
}
