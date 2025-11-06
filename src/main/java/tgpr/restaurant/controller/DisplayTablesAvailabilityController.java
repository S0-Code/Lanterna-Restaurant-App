package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.view.DisplayTablesAvailabilityView;

public class DisplayTablesAvailabilityController extends Controller<DisplayTablesAvailabilityView> {
    private final DisplayTablesAvailabilityView view = new DisplayTablesAvailabilityView(this);


    @Override
    public DisplayTablesAvailabilityView getView() {
        return view;
    }
}
