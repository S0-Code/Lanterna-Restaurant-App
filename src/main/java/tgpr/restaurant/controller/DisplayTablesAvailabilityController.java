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
        if (service == -1)
            return availableTables;
        List<Table> allTables = Table.getAll();

        for (Table table : allTables){
            if (isTableAvailable(table.getId(), Service.getByKey(service).getName(), Global.getTime().toLocalDate())){
                availableTables.add(table);
            }
        }

        return availableTables;
    }

    public void close(){
        view.close();
    }
    @Override
    public DisplayTablesAvailabilityView getView() {
        return view;
    }
}
