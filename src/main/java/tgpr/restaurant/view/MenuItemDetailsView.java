package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.MenuItemDetailsController;
import tgpr.restaurant.model.Product;

import java.util.List;

public class MenuItemDetailsView extends DialogWindow {
    private MenuItemDetailsController controller;
    private  Product product;
    public MenuItemDetailsView(MenuItemDetailsController controller, Product product) {
        super(product.getType().toString().equals("Menu") ? "Restaurant - Menu details" : product.getName());
        this.controller = controller;
        this.product = product;

        setHints(List.of(Hint.CENTERED));
        setCloseWindowWithEscape(true);

        Panel root = new Panel();
        setComponent(root);

        if (!product.getType().toString().equals("Menu")){
            new Label(product.getDescription()).addTo(root);
            new EmptySpace().addTo(root);
            new EmptySpace().addTo(root);
            new Label("Price : " + product.getPrice() + " €").addTo(root);


        }
        else{
            new Label("Menu :" + product.getName()).addTo(root);
            new EmptySpace().addTo(root);
            new Label(product.getDescription()).addTo(root);
            new EmptySpace().addTo(root);
            new Label("Menu price : " + product.getPrice() + " €").addTo(root);
            new Label("SAVINGS : ").addTo(root);

        }

        new EmptySpace().addTo(root);
        new EmptySpace().addTo(root);
        //Buttons don't work yet
        var buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL)).addTo(root);
        new Button("Add to cart", ()->{}).addTo(buttons);
        new Button("My cart", ()->{}).addTo(buttons);
        new Button("Go back", ()->{}).addTo(buttons);
    }
}
