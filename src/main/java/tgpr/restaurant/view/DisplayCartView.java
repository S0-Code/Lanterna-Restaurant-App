package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.DisplayCartController;
import tgpr.restaurant.model.Cart;
import tgpr.restaurant.model.Security;


import java.util.List;
import static tgpr.restaurant.model.Security.isLogged;

public class DisplayCartView extends DialogWindow {
    private final DisplayCartController controller;
    private ActionListBox articles;
    private Panel buttons;


    public DisplayCartView(DisplayCartController controller) {
        super("Restaurant – Mon panier");
        this.controller = controller;

        setHints(List.of(Hint.CENTERED));

        var root = createPanel();
        setComponent(root);
        refresh();
    }

    private Panel createPanel() {
        var panel = Panel.gridPanel(1);




        new Label("=== COMMANDE ===").addTo(panel);
        new EmptySpace().addTo(panel);
        if (!isLogged()){
            new Label("Connexion requise pour passer commande").addTo(panel);
            new EmptySpace().addTo(panel);
        }
        new Label("=== ARTICLES ===").addTo(panel);
        new EmptySpace().addTo(panel);

        this.articles = new ActionListBox().addTo(panel);

        new EmptySpace().addTo(panel);
        new EmptySpace().addTo(panel);

        buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL)).addTo(panel);

        new Button("Vider le panier", this::clear).addTo(buttons);
        new Button("Retour", controller::back).addTo(buttons);








        return panel;
    }

    private void refresh() {
        articles.clearItems();
        var cartItems = controller.getCartItems();
        if (cartItems.size() == 0)
            articles.addItem("Panier vide", ()->{});
        else{
            for (int i = 0; i < cartItems.size(); ++i){
                var article = cartItems.get(i);
                articles.addItem((i +1)  + ". " + article.getProduct().getName() + " x" + article.getQuantity() + " - " + article.getPrice() * article.getQuantity() + " €", ()->{
                    controller.editArticle(article);
                    refresh();
                });
            }
            if(Security.isLogged())
                buttons.addComponent(new Button("Valider", controller::confirmCart).addTo(buttons));

        }


    }
    private void clear(){
        controller.clearCart();
        refresh();
    }
}
