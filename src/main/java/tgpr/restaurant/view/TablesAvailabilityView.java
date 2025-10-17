package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.TablesAvailabilityController;
import tgpr.restaurant.controller.TestController;
import tgpr.restaurant.model.Table;

import java.util.List;

public class TablesAvailabilityView extends DialogWindow {

    private final TablesAvailabilityController controller;

    private ObjectTable<Table> tblTables;

    public TablesAvailabilityView(TablesAvailabilityController controller) {
        super("Test tables display");

        this.controller = controller;

        setHints(List.of(Hint.EXPANDED));

        var root = createPanel();
        setComponent(root);

        refresh();
    }

    private Panel createPanel() {
        var panel = Panel.gridPanel(1);

        tblTables = new ObjectTable<>(
                new ColumnSpec<>("id", Table::getId),
                new ColumnSpec<>("Capacité", Table::getCapacity),
                new ColumnSpec<>("Emplacement", Table::getLocation)
        ).centerCenter()
                .grow(true, true)
                .addTo(panel);

        tblTables.setSelectAction(this::displayTable);

        return panel;
    }

    private void displayTable() {
        controller.displayTable(tblTables.getSelected());
    }

    private void refresh() {
        var users = controller.getUsers();
        tblTables.setItems(users);
    }

}
