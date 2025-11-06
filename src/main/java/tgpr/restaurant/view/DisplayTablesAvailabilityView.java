package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.ColumnSpec;
import com.googlecode.lanterna.gui2.GridLayout;
import com.googlecode.lanterna.gui2.ObjectTable;
import com.googlecode.lanterna.gui2.Panel;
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

        var tables = Table.getAll();
        tablesTable.add(tables);

        return panel;
    }
}
