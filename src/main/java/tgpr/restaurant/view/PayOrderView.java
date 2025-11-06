package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.framework.*;
import tgpr.restaurant.controller.PayOrderController;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.OrderItem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PayOrderView extends DialogWindow {

    private final PayOrderController controller;

    public PayOrderView(PayOrderController controller) {
        super("Enregistrer le paiement");
        this.controller = controller;
        setHints(java.util.List.of(Window.Hint.CENTERED));

        // === Conteneur principal ===
        Panel root = new Panel(new LinearLayout(Direction.VERTICAL));
        root.setPreferredSize(new TerminalSize(70, 28));
        root.withBorder(Borders.singleLine("Informations de la commande"));

        var orderCtrl = controller.getParent();

        // === Informations de la commande ===
        String client = orderCtrl.getSelectedClient() != null
                ? orderCtrl.formatClient(orderCtrl.getSelectedClient())
                : "-";
        String table = orderCtrl.getSelectedTable() != null
                ? orderCtrl.formatTable(orderCtrl.getSelectedTable())
                : "À emporter";
        String type = orderCtrl.isTakeAway() ? "À emporter" : "Sur place";
        LocalDateTime date = orderCtrl.formatDate();

        root.addComponent(new Label("Client : " + client));
        root.addComponent(new Label("Date : " + date));
        root.addComponent(new Label("Table : " + table));
        root.addComponent(new Label("Type : " + type));

        // === Séparation ===
        root.addComponent(new EmptySpace());

        // === Articles ===
        root.addComponent(new Label("Articles :"));
        for (OrderItem item : orderCtrl.getOrderItems()) {
            var product = item.getProduct();
            root.addComponent(new Label(String.format(
                    "- %s x%d = %.2f €",
                    product.getName(),
                    item.getQuantity(),
                    item.getPrice() * item.getQuantity()
            )));
        }

        // === Séparation ===
        root.addComponent(new EmptySpace());

        // === Totaux ===
        double subtotal = orderCtrl.getSubtotal();
        double reduction = orderCtrl.getReduction();
        double total = orderCtrl.getTotal();

        root.addComponent(new Label(String.format("Sous-total : %.2f €", subtotal)));

        Label lblReduction = new Label(String.format("Remise : -%.2f €", reduction));
        lblReduction.setForegroundColor(TextColor.ANSI.RED);
        root.addComponent(lblReduction);

        Label lblTotal = new Label(String.format("Total : %.2f €", total));
        lblTotal.setForegroundColor(TextColor.ANSI.GREEN);
        root.addComponent(lblTotal);

        // === Grand espace avant paiement ===
        root.addComponent(new EmptySpace());
        root.addComponent(new EmptySpace());

        // === Méthode de paiement ===
        root.addComponent(new Label("Méthode de paiement :"));
        ComboBox<Order.PaymentMethod> cbPayment = new ComboBox<>(Order.PaymentMethod.values());
        cbPayment.setPreferredSize(new TerminalSize(20, 1));
        root.addComponent(new Label("Méthode :"));
        root.addComponent(cbPayment);

        // === Séparation ===
        root.addComponent(new EmptySpace());

        // === Boutons ===
        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("Confirmer le paiement", () -> {
            if (cbPayment.getSelectedItem() == null) {
                showPopup("Erreur", "Veuillez sélectionner une méthode de paiement.");
                return;
            }
            controller.confirmPayment(cbPayment.getSelectedItem());
            showPopup("Succès", "Commande enregistrée avec succès !");
            controller.getDisplayOrderView();
        }));

        buttons.addComponent(new Button("Annuler", this::close));

        root.addComponent(buttons);

        setComponent(root);
    }

    // === Popup d'information ===
    private void showPopup(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", popup::close));
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }
}
