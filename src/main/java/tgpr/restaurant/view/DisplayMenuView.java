package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.DisplayMenuController;
import tgpr.restaurant.model.Product;

import java.util.List;


public class DisplayMenuView extends BasicWindow {
    private final DisplayMenuController controller;

    private ActionListBox menusList;
    private ActionListBox startersList;
    private ActionListBox mainsList;
    private ActionListBox dessertsList;
    private ActionListBox drinksList;

    public DisplayMenuView(DisplayMenuController controller) {
        super("Restaurant – Menu");
        this.controller = controller;

        setHints(List.of(Hint.CENTERED));

        var root = createPanel();
        setComponent(root);

//        refresh();
    }
    private Panel createPanel() {
        var panel = Panel.gridPanel(1);
        new Label("↑↓ pour naviguer, Entrée: menus→détails").addTo(panel);
        List<Product> products = controller.getProducts();

        new Label("=== MENUS ===").addTo(panel);
        this.menusList = new ActionListBox().addTo(panel);
        fillListByType(menusList, products, "Menu", controller);
        new EmptySpace().addTo(panel);

        new Label("=== ENTRÉES ===").addTo(panel);
        this.startersList = new ActionListBox().addTo(panel);
        fillListByType(startersList, products, "Starter", controller);
        new EmptySpace().addTo(panel);

        new Label("=== PLATS PRINCIPAUX ===").addTo(panel);
        this.mainsList = new ActionListBox().addTo(panel);
        fillListByType(mainsList, products, "Main", controller);
        new EmptySpace().addTo(panel);

        new Label("=== DESSERTS ===").addTo(panel);
        this.dessertsList = new ActionListBox().addTo(panel);
        fillListByType(dessertsList, products, "Dessert", controller);
        new EmptySpace().addTo(panel);

        new Label("=== BOISSONS ===").addTo(panel);
        this.drinksList = new ActionListBox().addTo(panel);
        fillListByType(drinksList, products, "Drink", controller);


        new EmptySpace().addTo(panel);

        new EmptySpace().addTo(panel);

        var buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL)).addTo(panel);
        new Button("Mon panier", this::displayCart).addTo(buttons);
        new Button("Retour", this::back).addTo(buttons);

        return panel;
    }
    private static void fillListByType(ActionListBox actionListBox, List<Product> productsList, String type, DisplayMenuController controller){
        int i = 1;
        for (Product product : productsList){
            if (product.getType().toString().equals(type)){
                actionListBox.addItem(i + ". " + product.getName() + " - " + product.getPrice() + " €", ()->{
                    controller.displayMenuItemDetails(product);
                });
                ++i;
            }
        }
    }
    private void back(){
        controller.back();
    }
    private void displayCart(){
        controller.displayCart();
    }
//    private void refresh() {
//        var products = controller.getProducts();
//        tblProducts.setItems(products);
//    }
}
