package tgpr.restaurant.controller;

import tgpr.restaurant.model.Table;
import tgpr.restaurant.view.TablesAvailabilityView;
import tgpr.framework.Controller;

import java.util.List;

public class TablesAvailabilityController extends Controller<TablesAvailabilityView> {
    private final TablesAvailabilityView view = new TablesAvailabilityView(this);

    @Override
    public TablesAvailabilityView getView() {
        return view;
    }

    public List<Table> getUsers() {
        return Table.getAll();
    }

    public void displayTable(Table table) {
        showInfo("Vous avez sélectionné : " + table.getId() + " " + table.getLocation() + " " + table.getCapacity());
    }
}
