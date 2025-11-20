package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.DisplayMenuItemController;
import tgpr.restaurant.model.MenuItem;
import tgpr.restaurant.model.Product;

import java.util.List;

public class DisplayMenuItemView extends DialogWindow {
    private DisplayMenuItemController controller;
    private  Product product;
    public DisplayMenuItemView(DisplayMenuItemController controller, Product product) {
        super(product.getType().toString().equals("Menu") ? "Restaurant - Détails du menu" : product.getName());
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
            new Label("Prix : " + product.getPrice() + " €").addTo(root);


        }
        else{
            new Label("Menu :" + product.getName()).addTo(root);
            new EmptySpace().addTo(root);
            new Label(product.getDescription()).addTo(root);
            new EmptySpace().addTo(root);
            new Label("    Prix du menu : " + product.getPrice() + " €").addTo(root);
            new EmptySpace().addTo(root);
            new Label("    Plats inclus dans ce menu : ").addTo(root);
            List<MenuItem> allPlates = product.getMenuMenuItems();
            List<MenuItem> starters = allPlates.stream()
                    .filter(item -> item.getProduct().getType().toString().equals("Starter"))
                    .toList();
            new EmptySpace().addTo(root);
            new Label(" === ENTRÉES ===").addTo(root);
            displayProducts(starters, root);
            new EmptySpace().addTo(root);
            new Label(" === PLATS PRINCIPAUX ===").addTo(root);
            List<MenuItem> mains = product.getMenuMenuItems().stream()
                    .filter(item -> item.getProduct().getType().toString().equals("Main"))
                    .toList();
            displayProducts(mains, root);
            new EmptySpace().addTo(root);
            new Label("=== DESSERTS ===").addTo(root);
            List<MenuItem> desserts = product.getMenuMenuItems().stream()
                    .filter(item -> item.getProduct().getType().toString().equals("Dessert"))
                    .toList();
            displayProducts(desserts, root);
            new EmptySpace().addTo(root);
            new EmptySpace().addTo(root);

            double totalAllPlates = 0;

            for (MenuItem plate : allPlates){
                totalAllPlates += plate.getProduct().getPrice();
            }

            new Label("--------------------------------------------------").addTo(root);
            new Label("Total des plats à l'unité : " + totalAllPlates + " €").addTo(root);
            double savings  = totalAllPlates - product.getPrice();
            new Label("Économie réalisée : " + savings + " €").addTo(root);






        }

        new EmptySpace().addTo(root);
        new EmptySpace().addTo(root);
        //Buttons don't work yet
        var buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL)).addTo(root);
        new Button("Ajouter au panier", this::addToCart).addTo(buttons);
        new Button("Mon panier", this::displayCart).addTo(buttons);
        new Button("Retour", this::back).addTo(buttons);
    }

    public void displayProducts (List<MenuItem> list, Panel panel) {
        for(MenuItem menuItem : list){
            Product itemProduct = menuItem.getProduct();
            new Label(itemProduct.getName() +  " - " + itemProduct.getPrice() + " €").addTo(panel);
            new Label(itemProduct.getDescription()).addTo(panel);
        }
    }
    private void addToCart(){
        controller.addToCart();
        this.close();
    }
    private void displayCart(){
        this.close();
        controller.displayCart();
    }
    private void back(){
        this.close();
        controller.back();

    }


}
