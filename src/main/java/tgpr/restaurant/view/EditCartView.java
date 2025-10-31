package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.EditCartController;
import tgpr.restaurant.model.Cart;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Security;

import java.util.List;

public class EditCartView extends DialogWindow {
    private final EditCartController controller;
    private final Cart cart;
    private final OrderItem article;
    private int quantity;
    private Label qtyLabel;


    public EditCartView(EditCartController controller, OrderItem article) {
        super("Modifier la quantité");

        this.controller = controller;
        this.cart = Security.currentCart();
        this.article = article;


        setHints(List.of(Hint.CENTERED));
        setCloseWindowWithEscape(true);

        Panel root = new Panel();
        setComponent(root);


        root.addComponent(new Label(article.getProduct().getName()));
        new EmptySpace().addTo(root);



        qtyLabel  = new Label("").addTo(root);

        new EmptySpace().addTo(root);

        var buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL)).addTo(root);

        Button increase = new Button("< +1 >", this::increase).addTo(buttons);
        Button decrease = new Button("< -1 >", this::decrease).addTo(buttons);
        Button remove = new Button("Supprimer", this::remove).addTo(buttons);
        Button back = new Button("Retour", this::back).addTo(buttons);

        refresh();



    }

    private void refresh() {
        quantity = cart.getQuantity(article);
        if (quantity == -1)
            this.close();
        else
            qtyLabel.setText("Quantité actuelle : " + quantity);
    }

    private void remove() {
        controller.removeItem();
        refresh();
    }
    private void increase(){
        controller.increase();
        refresh();
    }


    private void decrease() {
        controller.decrease();
        refresh();
    }
    private void back(){
        controller.back();
    }




}
