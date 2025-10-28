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
        boolean itemAlreadyInCart = false;
        for (OrderItem cartItem : Security.currentCart()){
            if (cartItem.getProductId() == product.getId()){
                cartItem.setQuantity(cartItem.getQuantity() +1);
                itemAlreadyInCart = true;
            }
        }
        if (!itemAlreadyInCart)
            Security.currentCart().add(new OrderItem(0, product.getId(), 1, product.getPrice()));

        MessageDialog.showMessageDialog(
                view.getTextGUI(),
                "Succès",
                product.getName() +" ajouté au panier",
                MessageDialogButton.OK
        );
    }

    public void displayCart(){
        System.out.println(Security.currentCart());
    }

    @Override
    public DisplayMenuItemView getView() {
        return view;
    }
}
