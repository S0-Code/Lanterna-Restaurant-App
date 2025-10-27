package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.view.DisplayMenuItemView;

public class DisplayMenuItemController extends Controller<DisplayMenuItemView> {
    private final DisplayMenuItemView view ;
    private final Product product;

    public DisplayMenuItemController(Product product) {
        this.product = product;
        this.view = new DisplayMenuItemView(this, product);
    }

    @Override
    public DisplayMenuItemView getView() {
        return view;
    }
}
