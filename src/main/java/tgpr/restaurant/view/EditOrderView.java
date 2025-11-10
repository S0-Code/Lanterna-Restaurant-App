package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import com.googlecode.lanterna.gui2.table.Table;
import tgpr.restaurant.controller.EditOrderController;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.User;

public class EditOrderView extends DialogWindow {

    private final EditOrderController controller;

    // VARIABLES D'INSTANCE pour les composants qui doivent être mis à jour
    private Table<String> orderTable;
    private Label lblTotal;

    public EditOrderView(EditOrderController controller) {
        super("Modifier une commande");
        this.controller = controller;

        // --- Fond principal ---
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 30));

        Panel root = new Panel(new LinearLayout(Direction.VERTICAL));
        root.setPreferredSize(new TerminalSize(100, 25));
        root.withBorder(Borders.singleLine("Modifier une commande"));
        background.addComponent(root, BorderLayout.Location.CENTER);

        setComponent(background);
        new EmptySpace().addTo(root);

        // === Informations de la commande ===
        root.addComponent(new Label("Informations de la commande :"));
        Panel panelInfos = new Panel(new GridLayout(2));
        new EmptySpace().addTo(root);

        // --- Client ---
        panelInfos.addComponent(new Label("Client :"));
        ComboBox<String> cbClient = new ComboBox<>(controller.getClients().stream()
                .map(c -> c.getLastName() + ", " + c.getFirstName()).toList());
        if (controller.getSelectedClient() != null)
            cbClient.setSelectedItem(controller.getSelectedClient().getLastName() + ", " + controller.getSelectedClient().getFirstName());
        panelInfos.addComponent(cbClient);

        // --- Table ---
        panelInfos.addComponent(new Label("Table :"));
        ComboBox<String> cbTable = new ComboBox<>(controller.getTables().stream()
                .map(t -> "Table " + t.getId() + " (" + t.getCapacity() + " places)").toList());
        if (controller.getSelectedTable() != null)
            cbTable.setSelectedItem("Table " + controller.getSelectedTable().getId() + " (" + controller.getSelectedTable().getCapacity() + " places)");
        panelInfos.addComponent(cbTable);

        // --- Service ---
        panelInfos.addComponent(new Label("Service :"));
        ComboBox<String> cbService = new ComboBox<>(controller.getServices().stream()
                .map(s -> s.getName()).distinct().toList());
        if (controller.getSelectedService() != null)
            cbService.setSelectedItem(controller.getSelectedService().getName());
        panelInfos.addComponent(cbService);

        // --- À emporter ---
        panelInfos.addComponent(new Label("À emporter :"));
        CheckBox chkTakeAway = new CheckBox();
        chkTakeAway.setChecked(controller.isTakeAway());
        panelInfos.addComponent(chkTakeAway);

        chkTakeAway.addListener(checked -> {
            if (checked) {
                cbTable.setSelectedItem(null);
                cbTable.setEnabled(false);
                controller.setTableByIndex(-1);
            } else {
                cbTable.setEnabled(true);
            }
        });

        // --- Nombre de personnes ---
        panelInfos.addComponent(new Label("Nombre de personnes :"));
        TextBox txtPeople = new TextBox(String.valueOf(controller.getNumberOfPeople()));
        panelInfos.addComponent(txtPeople);

        // --- Réduction ---
        panelInfos.addComponent(new Label("Réduction (€) :"));
        TextBox txtReduction = new TextBox(String.valueOf(controller.getReduction()));
        panelInfos.addComponent(txtReduction);

        txtReduction.setTextChangeListener((newText, changedAction) -> {
            try {
                double newReduction = Double.parseDouble(newText);
                controller.setReduction(newReduction);
                refreshOrderDisplay();

            } catch (NumberFormatException e) {
                // Ignore les saisies partielles/invalides. La validation complète se fera au clic du bouton.
            }
        });

        root.addComponent(panelInfos);

        // === Produits disponibles ===
        root.addComponent(new EmptySpace());
        root.addComponent(new Label("Produits disponibles :"));
        new EmptySpace().addTo(root);

        Table<String> productsTable = new Table<>("Nom", "Type", "Description", "Prix (€)");
        controller.getAvailableProducts().forEach(p ->
                productsTable.getTableModel().addRow(
                        p.getName(),
                        p.getType().name(),
                        p.getDescription(),
                        String.format("%.2f", p.getPrice()))
        );

        root.addComponent(productsTable);

        // === Articles de la commande ===
        root.addComponent(new EmptySpace());
        root.addComponent(new Label("Articles de la commande :"));

        // Initialisation des variables d'instance
        orderTable = new Table<>("Type", "Produit", "Quantité", "Prix unitaire", "Total");

        lblTotal = new Label(String.format(
                "Sous-total : %.2f€ - Réduction : %.2f€ = Total : %.2f€",
                controller.getSubtotal(), controller.getReduction(), controller.getTotal()));
        lblTotal.setLayoutData(Layouts.LINEAR_CENTER);
        lblTotal.setForegroundColor(TextColor.ANSI.GREEN);

        // Remplissage initial de la table via la nouvelle méthode
        refreshOrderDisplay();

        root.addComponent(orderTable);
        root.addComponent(lblTotal);

        // === Interaction : ajouter un produit ===
        productsTable.setSelectAction(() -> {
            int selected = productsTable.getSelectedRow();
            if (selected >= 0) {
                Product p = controller.getAvailableProducts().get(selected);
                // Appel de askQuantity avec -1 pour indiquer un nouvel article
                askQuantity(p, -1);
            }
        });

        // INTERACTION : Modifier/Supprimer un article de la commande
        orderTable.setSelectAction(() -> {
            int selected = orderTable.getSelectedRow();
            if (selected >= 0) {
                showEditDeleteOptions(selected);
            }
        });

        // === Boutons bas de page ===
        root.addComponent(new EmptySpace());
        Panel panelButtons = new Panel(new LinearLayout(Direction.HORIZONTAL));

        Button btnModifier = new Button("Modifier la commande", () -> {

            // Tenter de mettre à jour les données du contrôleur
            try {
                controller.setClientByIndex(cbClient.getSelectedIndex());
                controller.setTableByIndex(cbTable.getSelectedIndex());
                controller.setServiceByIndex(cbService.getSelectedIndex());
                controller.setTakeAway(chkTakeAway.isChecked());

                // Gérer l'erreur de conversion de txtPeople et AJOUTER la réduction
                controller.setNumberOfPeople(Integer.parseInt(txtPeople.getText()));

                // AJOUT : Lire la réduction
                controller.setReduction(Double.parseDouble(txtReduction.getText()));

            } catch (NumberFormatException e) {
                showError("Erreur de saisie", "Le nombre de personnes et la réduction doivent être des nombres valides.");
                return;
            } catch (Exception e) {
                // Attrape toutes autres erreurs inattendues ici (très improbable)
                showError("Erreur", "Une erreur inattendue est survenue: " + e.getMessage());
                return;
            }

            if (controller.getTotal() <= 0) {
                showInfoPopup("Erreur", "Votre commande est vide. Veuillez ajouter au moins un produit.");
                return;
            }

            showConfirmation(lblTotal.getText());
        });

        Button btnSupprimer = new Button("Supprimer", () -> {

//            var user = tgpr.restaurant.model.Security.getLoggedUser();
//            boolean isPaid = (controller.getCurrentOrder().getPaymentMethod() != null);
//            boolean isAuthorized = (user.getRole() == User.Role.Employee
//                    || user.getRole() == User.Role.Boss);
//
//            if ( !isAuthorized && !isPaid) {
//                showError("Accès refusé", "Un employé ne peut supprimer qu'une commande pas payée.");
//                return;
//            }
            controller.deleteOrder();

            showCancelConfirmation(controller.getCurrentOrder());
        });

        Button btnRetour = new Button("Retour", this::close);

        panelButtons.addComponent(btnModifier);
        panelButtons.addComponent(btnSupprimer);
        panelButtons.addComponent(btnRetour);
        root.addComponent(panelButtons);

        setComponent(root);
    }

    //  MÉTHODE Rafraîchit la table et le total
    private void refreshOrderDisplay() {
        orderTable.getTableModel().clear();

        controller.getOrderItems().forEach(item ->
                orderTable.getTableModel().addRow(
                        item.getProduct().getType().name(),
                        item.getProduct().getName(),
                        String.valueOf(item.getQuantity()),
                        String.format("%.2f", item.getPrice()),
                        String.format("%.2f", item.getPrice() * item.getQuantity())
                )
        );

        lblTotal.setText(String.format(
                "Sous-total : %.2f€ - Réduction : %.2f€ = Total : %.2f€",
                controller.getSubtotal(), controller.getReduction(), controller.getTotal()));
    }

    // MÉTHODE : Options Modifier/Supprimer un article existant
    private void showEditDeleteOptions(int itemIndex) {
        OrderItem item = controller.getOrderItem(itemIndex);
        if (item == null) return;

        BasicWindow popup = new BasicWindow("Action pour " + item.getProduct().getName());
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Que voulez-vous faire avec " + item.getProduct().getName() + " ?"));

        Panel btns = new Panel(new LinearLayout(Direction.HORIZONTAL));

        btns.addComponent(new Button("Modifier quantité", () -> {
            popup.close();
            // Appel de askQuantity avec l'index de l'article à modifier
            askQuantity(item.getProduct(), itemIndex);
        }));

        btns.addComponent(new Button("Supprimer la ligne", () -> {
            controller.removeProduct(itemIndex);
            refreshOrderDisplay();
            popup.close();
        }));

        btns.addComponent(new Button("Annuler", popup::close));

        panel.addComponent(new EmptySpace());
        panel.addComponent(btns);
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    // === POPUP quantité ===
    // MÉTHODE MODIFIÉE : Gère l'ajout (itemIndex = -1) et la modification (itemIndex >= 0)
    private void askQuantity(Product product, int itemIndex) {
        boolean isNew = itemIndex == -1;
        int initialQty = isNew ? 1 : controller.getOrderItem(itemIndex).getQuantity();

        BasicWindow popup = new BasicWindow("Quantité");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Quantité pour " + product.getName() + " :"));
        // Utiliser la quantité initiale
        TextBox txtQty = new TextBox(String.valueOf(initialQty)).setPreferredSize(new TerminalSize(10, 1));
        panel.addComponent(txtQty);

        Panel btns = new Panel(new LinearLayout(Direction.HORIZONTAL));
        btns.addComponent(new Button("OK", () -> {
            try {
                int qty = Integer.parseInt(txtQty.getText());

                if (isNew) {
                    controller.addProduct(product, qty);
                } else {
                    controller.updateProductQuantity(itemIndex, qty);
                }

                // Rafraîchir l'affichage
                refreshOrderDisplay();
                popup.close();
            } catch (NumberFormatException e) {
                showPopup("Erreur", "Quantité invalide !");
            }
        }));
        btns.addComponent(new Button("Annuler", popup::close));

        panel.addComponent(new EmptySpace());
        panel.addComponent(btns);
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    // === POPUP confirmation ===
    // Dans EditOrderView.java, méthode showConfirmation

    private void showConfirmation(String summaryText) {
        BasicWindow popup = new BasicWindow("Confirmation");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Voulez-vous enregistrer les modifications ?"));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Label(summaryText));

        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("Oui", () -> {
            try {
                // L'appel à updateOrder peut lancer la SecurityException si la commande est payée,
                // ou une IllegalStateException si les règles métier ne sont pas respectées.
                controller.updateOrder();

                // Si la ligne ci-dessus réussit :
                showPopup("Succès", "Commande modifiée avec succès !");
                popup.close();
            } catch (Exception e) {
                // CATCH : Intercepte l'exception levée par le contrôleur
                showError("Erreur de modification", e.getMessage());
                popup.close(); // Ferme le popup de confirmation
            }
        }));
        buttons.addComponent(new Button("Non", popup::close));
        panel.addComponent(new EmptySpace());
        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    // === POPUP génériques ===
    private void showPopup(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", () -> {
            popup.close();
            controller.getDisplayOrder();
        }));
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    private void showInfoPopup(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", popup::close));
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    public void showError(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", popup::close));
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    public void showInfo(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", () -> {
            popup.close();
            controller.getDisplayOrder();
        }));
        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

    public void showCancelConfirmation(Order order) {
        BasicWindow popup = new BasicWindow("Confirmation");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        // Message principal
        panel.addComponent(new Label("Voulez-vous vraiment annuler cette commande ?"));
        panel.addComponent(new EmptySpace());

        // Affiche quelques infos utiles sur la commande
        panel.addComponent(new Label("Client : " + order.getClient().getLastName() + ", " + order.getClient().getFirstName()));
        panel.addComponent(new Label("Date : " + order.getOrderDate()));
        panel.addComponent(new Label("Service : " + order.getService().getName()));
        panel.addComponent(new Label("Table : " + (order.getTable() != null ? order.getTable().getId() : "Aucune (à emporter)")));
        panel.addComponent(new EmptySpace());

        // Boutons Oui / Non
        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));

        buttons.addComponent(new Button("Oui", () -> {
            try {
                order.delete(); // suppression réelle dans la base
                popup.close();
                showPopup("Succès", "La commande a été supprimée avec succès !");
            } catch (Exception e) {
                popup.close();
                showError("Erreur", "Impossible de supprimer la commande : " + e.getMessage());
            }
        }));

        buttons.addComponent(new Button("Non", popup::close));

        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));

        this.getTextGUI().addWindowAndWait(popup);
    }


}