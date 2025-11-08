package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Global;
import tgpr.restaurant.model.Service;
import tgpr.restaurant.model.Table;
import tgpr.restaurant.view.DisplayTablesAvailabilityView;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static tgpr.restaurant.model.Reservation.isTableAvailable;
import static tgpr.restaurant.model.Service.getServiceIdFunctionGlobalTime;

public class DisplayTablesAvailabilityController extends Controller<DisplayTablesAvailabilityView> {
    private final DisplayTablesAvailabilityView view = new DisplayTablesAvailabilityView(this);

    public List<Table> getAvailableTables(){
        List<Table> availableTables = new ArrayList<>();
        int service = getServiceIdFunctionGlobalTime();
        System.out.println("service id = " + service);
        System.out.println("global time = " + Global.getTime());

        if (service == -1)
            return availableTables;
        List<Table> allTables = Table.getAll();

        for (Table table : allTables){
            boolean dispo = isTableAvailable(table.getId(), Service.getByKey(service).getName(), Global.getTime().toLocalDate());
            System.out.println("Debug table " + table.getId() + " dispo = " + dispo);

            if (dispo){
                availableTables.add(table);
            }
        }
        System.out.println("DEBUG nb tables dispo calculé = " + availableTables.size());

        return availableTables;
    }

    public void close(){
        view.close();
    }
    @Override
    public DisplayTablesAvailabilityView getView() {
        return view;
    }

    public int getOrderCountForTable(int id) {
        return Table.getByKey(id).getOrders().size();
    }

    public int getReservationCount(int id) {
        return Table.getByKey(id).getReservations().size();
    }
}
