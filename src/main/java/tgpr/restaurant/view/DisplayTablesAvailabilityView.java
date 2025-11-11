package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.DisplayTablesAvailabilityController;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.Table;
import tgpr.restaurant.model.User;

import java.util.ArrayList;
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

        List<ColumnSpec<Table>> columns = new ArrayList<>();

        columns.add(new ColumnSpec<>("Id", Table::getId));
        columns.add(new ColumnSpec<>("Capacité", Table::getCapacity));
        columns.add(new ColumnSpec<>("Emplacement", Table::getLocation));

        if (Security.getLoggedUser().getRole() == User.Role.Boss || Security.getLoggedUser().getRole() == User.Role.Employee ){
            columns.add(new ColumnSpec<>("Nb Commandes",t -> {
                return controller.getOrderCountForTable(t.getId());
            }));
            columns.add(new ColumnSpec<>("Nb Réservations", t -> {
                return controller.getReservationCount(t.getId());
            }));
        }

        ObjectTable<Table> tablesTable = new ObjectTable<>(columns.toArray(new ColumnSpec[0]));

        tablesTable.addTo(panel);

        var tables = controller.getAvailableTables();
        if (tables.isEmpty()){
            new Label("Aucune table disponible pour la date et l'heure actuelle.").addTo(panel);
        }else {
            for(Table table : tables){
                tablesTable.add(table);
            }
        }

        new EmptySpace().addTo(panel);
        Button close = new Button("Fermer", controller::close);
        close.centerCenter().addTo(panel);


        return panel;
    }
}
