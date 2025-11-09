package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.DisplayCartView;


import java.util.List;

import static tgpr.restaurant.model.Security.*;
import static tgpr.restaurant.model.Service.getNextServiceIdFunctionGlobalTime;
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
        if (!isLogged()){
            showMessage("Vous devez vous connecter pour passer une commande", "Connexion requise", "OK");
            navigateTo(new LoginController());
        }
        else {
            if (currentCart().getCartItems().isEmpty()){
                showMessage("Panier vide, veuillez sélectionner au moins un article", "Paner vide", "OK");
                navigateTo(new DisplayMenuController());
            }
            else {
                if (getServiceIdFunctionGlobalTime() == -1 ){
                    int nextService = getNextServiceIdFunctionGlobalTime();
                    if (nextService == -1)
                        showMessage("Plus aucun service disponible aujourd'hui", "Restaurant fermé", "OK");
                    else
                        saveOrder(nextService);
                } else {
                    saveOrder(getServiceIdFunctionGlobalTime());

                }
            }

        }



    }


    private void saveOrder(int service){
        Order order = new Order(
                Global.getTime().toLocalDate(),
                Security.getLoggedUser().getId(),
                true,
                true,
                service,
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
