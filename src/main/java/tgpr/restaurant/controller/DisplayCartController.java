package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.DisplayCartView;


import java.util.List;

import static tgpr.restaurant.model.Service.getServiceIdFunctionGlobalTime;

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
        }

    }
    public void editArticle(OrderItem article){
        navigateTo(new EditCartController(article));
    }
    public void confirmCart(){
        if (getServiceIdFunctionGlobalTime() == -1 ){
            showMessage("Désolé, le restaurant est actuellement fermé, merci de réessayer ultérieurement.", "Restaurant fermé", "OK");
        } else {
            Order order = new Order(
                    Global.getTime().toLocalDate(),
                    Security.getLoggedUser().getId(),
                    true,
                    true,
                    getServiceIdFunctionGlobalTime(),
                    1
            );
            order = order.save();

            for (OrderItem orderItem: Security.currentCart().getCartItems()){
                OrderItem finalOrderItem = orderItem.copy();
                finalOrderItem.setOrderId(order.getId());
                finalOrderItem.save();
            }
            showMessage(
                    "Votre commande a bien été enregistrée avec le numéro " + order.getId() + "!",
                    "Succès",
                    "OK"
                    );
            Security.currentCart().clear();
            view.close();
        }


    }
}
