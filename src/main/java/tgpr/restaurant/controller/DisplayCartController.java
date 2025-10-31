package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.DisplayCartView;


import java.util.List;

public class DisplayCartController extends Controller<DisplayCartView> {
    private final DisplayCartView view = new DisplayCartView(this);

    @Override
    public DisplayCartView getView() {
        return view;
    }

    public List<OrderItem> getCartItems() {
        return Security.getLoggedUserOrGuest().getCart().getCartItems();
    }

    public void back(){
        view.close();
    }
    public void clearCart(){
        if (askConfirmation("Etes-vous sûr de vouloir vider votre panier ?", "Vider le panier")) {
            Security.currentCart().clear();
            view.close();
            navigateTo(new DisplayCartController());
        }

    }
    public void editArticle(OrderItem article){
        navigateTo(new EditCartController(article));
    }
    public void confirmCart(){

    }
}
