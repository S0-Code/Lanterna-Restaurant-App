package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.PayOrderController;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.OrderItem;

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

        Order order = controller.getOrder();

        // === Informations générales ===
        root.addComponent(new Label("Client : " + order.getClient().getFirstName() + " " + order.getClient().getLastName()));
        root.addComponent(new Label("Date : " + order.getOrderDate()));
        root.addComponent(new Label("Service : " + order.getService().getName()));

        String tableInfo = order.getTakeAway()
                ? "À emporter"
                : (order.getTable() != null ? "Table " + order.getTable().getId() : "-");

        root.addComponent(new Label("Type : " + (order.getTakeAway() ? "À emporter" : "Sur place")));
        root.addComponent(new Label("Table : " + tableInfo));

        if (!order.getTakeAway()) {
            root.addComponent(new Label("Personnes : " + order.getEffectivePeopleCount()));
        }

        root.addComponent(new EmptySpace());

        // === Articles ===
        root.addComponent(new Label("Articles :"));
        for (OrderItem item : order.getOrderItems()) {
            root.addComponent(new Label(String.format(
                    "- %s x%d = %.2f €",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getPrice() * item.getQuantity()
            )));
        }

        root.addComponent(new EmptySpace());

        // === Totaux ===
        double subtotal = controller.getSubtotal();
        double reduction = controller.getReduction();
        double total = controller.getTotal();

        root.addComponent(new Label(String.format("Sous-total : %.2f €", subtotal)));

        Label lblReduction = new Label(String.format("Remise : -%.2f €", reduction));
        lblReduction.setForegroundColor(TextColor.ANSI.RED);
        root.addComponent(lblReduction);

        Label lblTotal = new Label(String.format("Total : %.2f €", total));
        lblTotal.setForegroundColor(TextColor.ANSI.GREEN);
        root.addComponent(lblTotal);

        root.addComponent(new EmptySpace());
        root.addComponent(new EmptySpace());

        // === Méthode de paiement ===
        root.addComponent(new Label("Méthode de paiement :"));
        ComboBox<Order.PaymentMethod> cbPayment = new ComboBox<>(Order.PaymentMethod.values());
        cbPayment.setPreferredSize(new TerminalSize(20, 1));
        root.addComponent(new Label("Méthode :"));
        root.addComponent(cbPayment);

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
            controller.goBack();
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
//        this.getTextGUI().addWindowAndWait(popup);
    }
}
