package tgpr.restaurant.model;

import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private static List<OrderItem> cartItems = new ArrayList<OrderItem>();

    public void addToCart(Product product){
        boolean itemAlreadyInCart = false;
        for (OrderItem cartItem : cartItems){
            if (cartItem.getProductId() == product.getId()){
                cartItem.setQuantity(cartItem.getQuantity() +1);
                itemAlreadyInCart = true;
            }
        }
        if (!itemAlreadyInCart)
            cartItems.add(new OrderItem(0, product.getId(), 1, product.getPrice()));
    }
    public int getQuantity (OrderItem article){
        int index = cartItems.indexOf(article);
        return cartItems.get(index).getQuantity();
    }
    public void setQuantity(OrderItem article, int quantity){
        int index = cartItems.indexOf(article);
        cartItems.get(index).setQuantity(quantity);
    }

    public List<OrderItem> getCartItems() {
        return cartItems;
    }

    public void clear(){
        cartItems.clear();
    }
}
