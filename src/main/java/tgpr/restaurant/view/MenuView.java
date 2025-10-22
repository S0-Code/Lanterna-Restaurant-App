package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.MenuController;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.User;

import java.util.ArrayList;
import java.util.List;


public class MenuView extends DialogWindow {
    private final MenuController controller;

    private ActionListBox menusList;
    private ActionListBox startersList;
    private ActionListBox mainsList;
    private ActionListBox dessertsList;
    private ActionListBox drinksList;

    public MenuView(MenuController controller) {
        super("Restaurant - Carte du restaurant");
        this.controller = controller;

        setHints(List.of(Hint.CENTERED));

        var root = createPanel();
        setComponent(root);

//        refresh();
    }
    private Panel createPanel() {
        var panel = Panel.gridPanel(1);

        List<Product> products = Product.getAll();

        new Label("=== MENUS ===").addTo(panel);
        this.menusList = new ActionListBox().addTo(panel);
        fillListByType(menusList, products, "Menu");
        new EmptySpace().addTo(panel);

        new Label("=== STARTERS ===").addTo(panel);
        this.startersList = new ActionListBox().addTo(panel);
        fillListByType(startersList, products, "Starter");
        new EmptySpace().addTo(panel);

        new Label("=== MAINS ===").addTo(panel);
        this.mainsList = new ActionListBox().addTo(panel);
        fillListByType(mainsList, products, "Main");
        new EmptySpace().addTo(panel);

        new Label("=== DESSERTS ===").addTo(panel);
        this.dessertsList = new ActionListBox().addTo(panel);
        fillListByType(dessertsList, products, "Dessert");
        new EmptySpace().addTo(panel);

        new Label("=== DRINKS ===").addTo(panel);
        this.drinksList = new ActionListBox().addTo(panel);
        fillListByType(drinksList, products, "Drink");

        return panel;
    }
    private static void fillListByType(ActionListBox actionListBox, List<Product> productsList, String type){
        int i = 1;
        for (Product product : productsList){
            if (product.getType().toString().equals(type)){
                actionListBox.addItem(i + ". " + product.getName() + " - " + product.getPrice(), ()->{});
                ++i;
            }
        }

    }
//    private void refresh() {
//        var products = controller.getProducts();
//        tblProducts.setItems(products);
//    }
}
