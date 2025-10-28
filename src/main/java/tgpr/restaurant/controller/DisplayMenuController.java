package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.DisplayMenuView;

import java.util.List;

public class DisplayMenuController extends Controller<DisplayMenuView> {
    private final DisplayMenuView view = new DisplayMenuView(this);
    public void back(){
        navigateTo(new HomeController());
    }
    public void displayCart(){
        System.out.println(Security.currentCart());
    }

    @Override
    public DisplayMenuView getView() {
        return view;
    }

    public List<Product> getProducts() {
        return Product.getAll();
    }

    public void displayMenuItemDetails(Product product){
        navigateTo(new DisplayMenuItemController(product));
    }
}
