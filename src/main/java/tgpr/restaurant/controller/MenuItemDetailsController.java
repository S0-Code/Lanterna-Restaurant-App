package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.MenuItem;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.view.MenuItemDetailsView;

public class MenuItemDetailsController extends Controller<MenuItemDetailsView> {
    private final MenuItemDetailsView view ;
    private final Product product;

    public MenuItemDetailsController(Product product) {
        this.product = product;
        this.view = new MenuItemDetailsView(this, product);
    }

    @Override
    public MenuItemDetailsView getView() {
        return view;
    }
}
