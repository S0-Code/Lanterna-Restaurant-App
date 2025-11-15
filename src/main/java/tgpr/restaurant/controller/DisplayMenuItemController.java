package tgpr.restaurant.controller;

import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.DisplayMenuItemView;

import java.util.ArrayList;
import java.util.List;

public class DisplayMenuItemController extends Controller<DisplayMenuItemView> {
    private final DisplayMenuItemView view ;
    private final Product product;

    public DisplayMenuItemController(Product product) {
        this.product = product;
        this.view = new DisplayMenuItemView(this, product);
    }
    public void back(){
        navigateTo(new DisplayMenuController());
    }
    public void addToCart(){
        Security.currentCart().addToCart(product);
        System.out.println(product);
        System.out.println(Security.currentCart().getCartItems());
        MessageDialog.showMessageDialog(
                view.getTextGUI(),
                "Succès",
                product.getName() +" ajouté au panier",
                MessageDialogButton.OK
        );
    }

    public void displayCart(){
        navigateTo(new DisplayCartController());
    }

    @Override
    public DisplayMenuItemView getView() {
        return view;
    }
}
