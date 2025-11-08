package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.DisplayMenuView;

import java.util.ArrayList;
import java.util.List;

public class DisplayMenuController extends Controller<DisplayMenuView> {
    private final DisplayMenuView view = new DisplayMenuView(this);
    public void back(){
        navigateTo(new HomeController());
    }
    public void displayCart(){
        navigateTo(new DisplayCartController());
    }

    @Override
    public DisplayMenuView getView() {
        return view;
    }

    public List<Product> getProducts() {
        List<Product> allProducts = Product.getAll();
        List<Product> nonArchivedProducts = new ArrayList<>();
        for (Product product : allProducts){
            if (!product.getArchived())
                nonArchivedProducts.add(product);
        }
        return nonArchivedProducts;
    }

    public void displayMenuItemDetails(Product product){
        navigateTo(new DisplayMenuItemController(product));
    }
}
