package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.view.DisplayOrderView;

public class DisplayOrderController extends Controller<DisplayOrderView> {
    private final DisplayOrderView view;

    public DisplayOrderController() {
        this.view = new DisplayOrderView(this);
    }

    @Override
    public DisplayOrderView getView() {
        return view;
    }
}

