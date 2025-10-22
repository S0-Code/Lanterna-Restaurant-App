package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.ColumnSpec;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.ObjectTable;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.MenuController;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.User;

import java.util.List;


public class MenuView extends DialogWindow {
    private final MenuController controller;

    private ObjectTable<Product> tblProducts;

    public MenuView(MenuController controller) {
        super("Restaurant - Carte du restaurant");
        this.controller = controller;

        setHints(List.of(Hint.CENTERED));

        var root = createPanel();
        setComponent(root);

        refresh();
    }
    private Panel createPanel() {
        var panel = Panel.gridPanel(1);

        Label label = new Label("=== Proucts ===").addTo(panel);
        tblProducts = new ObjectTable<>(
                new ColumnSpec<>("Name", Product::getName),
                new ColumnSpec<>("Description", Product::getDescription),
                new ColumnSpec<>("Price", Product::getPrice)
        ).centerCenter()
                .grow(true, true)
                .addTo(panel);

//        tblProducts.setSelectAction(this::displayUser);

        return panel;
    }
    private void refresh() {
        var products = controller.getProducts();
        tblProducts.setItems(products);
    }
}
