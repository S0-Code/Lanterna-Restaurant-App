package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import com.googlecode.lanterna.gui2.table.Table;
import tgpr.framework.*;
import tgpr.restaurant.controller.CreateOrderController;
import tgpr.restaurant.model.Global;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Product;

public class CreateOrderView extends DialogWindow {

    private final CreateOrderController controller;

    // CHAMPS D'INSTANCE AJOUTÉS
    private Table<String> orderTable;
    private Label lblTotal;

    public CreateOrderView(CreateOrderController controller) {
        super("Créer une commande - Date : " + Global.getFormattedTime());
        this.controller = controller;

        // --- Fond principal ---
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 30));

        // --- Contenu principal ---
        Panel root = new Panel(new LinearLayout(Direction.VERTICAL));
        root.setPreferredSize(new TerminalSize(100, 25));
        root.withBorder(Borders.singleLine("Nouvelle commande"));
        background.addComponent(root, BorderLayout.Location.CENTER);

        setComponent(background);

        new EmptySpace().addTo(root);

        // === Informations de la commande ===
        root.addComponent(new Label("Informations de la commande :"));
        Panel panelInfos = new Panel(new GridLayout(2));
        new EmptySpace().addTo(root);


        panelInfos.addComponent(new Label("Client :"));
        ComboBox<String> cbClient = new ComboBox<>(controller.getClients().stream()
                .map(controller::formatClient).toList());
        panelInfos.addComponent(cbClient);

        panelInfos.addComponent(new Label("Table :"));
        ComboBox<String> cbTable = new ComboBox<>(controller.getTables().stream()
                .map(controller::formatTable).toList());
        panelInfos.addComponent(cbTable);

        panelInfos.addComponent(new Label("Service :"));
        ComboBox<String> cbService = new ComboBox<>(controller.getServices().stream()
                .map(controller::formatService).distinct().toList());
        panelInfos.addComponent(cbService);

        panelInfos.addComponent(new Label("À emporter :"));
        CheckBox chkTakeAway = new CheckBox();
        panelInfos.addComponent(chkTakeAway);

//  Quand on coche "À emporter", on désactive la sélection de table
        chkTakeAway.addListener((checked) -> {
            if (checked) {
                cbTable.setSelectedItem(null);   // vide la sélection
                cbTable.setEnabled(false);       // grise la comboBox
                controller.setTableByIndex(-1);  // envoie null côté controller
            } else {
                cbTable.setEnabled(true);        // réactive si décoché
            }
        });


        panelInfos.addComponent(new Label("Nombre de personnes :"));
        TextBox txtPeople = new TextBox("1");
        panelInfos.addComponent(txtPeople);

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

        // Gestion : à emporter = pas de table + nb personnes inutile
        chkTakeAway.addListener((checked) -> {

            if (checked) {
                // Désactive table
                cbTable.setSelectedItem(null);
                cbTable.setEnabled(false);
                controller.setTableByIndex(-1);

                // Désactive nombre de personnes
                txtPeople.setText("0");
                txtPeople.setEnabled(false);

            } else {
                cbTable.setEnabled(true);
                txtPeople.setEnabled(true);

                // Si réactivation → valeur par défaut
                if (txtPeople.getText().trim().equals("0")) {
                    txtPeople.setText("1");
                }
            }

            // Informer le controller
            controller.setTakeAway(checked);
        });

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

        // Dans CreateOrderView.java

// ...

        // === Articles de la commande ===
        root.addComponent(productsTable);
        root.addComponent(new EmptySpace());
        root.addComponent(new Label("Articles de la commande :"));

        // Remplacer les variables locales par les variables d'instance
        orderTable = new Table<>("Type", "Produit", "Quantité", "Prix unitaire", "Total");
        root.addComponent(orderTable);

        // Remplacer la variable locale par la variable d'instance
        lblTotal = new Label("Sous-total : 0.00€ - Réduction : 0.00€ = Total : 0.00€");
        lblTotal.setLayoutData(Layouts.LINEAR_CENTER);
        lblTotal.setForegroundColor(TextColor.ANSI.GREEN);
        root.addComponent(lblTotal);

        // APPEL ESSENTIEL : Remplissage initial
        refreshOrderDisplay();

        // === Interaction produit ===
        productsTable.setSelectAction(() -> {
            int selected = productsTable.getSelectedRow();
            if (selected >= 0) {
                Product p = controller.getAvailableProducts().get(selected);
                // Appel simplifié, sans passer la table ni le label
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

// ...

        // === Boutons bas de page ===
        root.addComponent(new EmptySpace());
        Panel panelButtons = new Panel(new LinearLayout(Direction.HORIZONTAL));


        Button btnCommander = new Button("Commander", () -> {

            // Sélection client + service obligatoire
            if (cbClient.getSelectedIndex() < 0 || cbService.getSelectedIndex() < 0) {
                showInfoPopup("Erreur", "Veuillez sélectionner un client et un service.");
                return;
            }

            controller.setClientByIndex(cbClient.getSelectedIndex());
            controller.setServiceByIndex(cbService.getSelectedIndex());
            controller.setTakeAway(chkTakeAway.isChecked());

// Nombre de personnes et Réduction
            try {
                controller.setNumberOfPeople(Integer.parseInt(txtPeople.getText()));

                // AJOUT : Lire la réduction
                controller.setReduction((int) Double.parseDouble(txtReduction.getText()));

            } catch (NumberFormatException e) {
                showInfoPopup("Erreur", "Le nombre de personnes et la réduction doivent être des nombres valides.");
                return;
            }

            // VÉRIFICATION AJOUTÉE : Réduction <= Sous-total (Total >= 0)
            if (controller.getReduction() > controller.getSubtotal()) {
                showInfoPopup("Erreur", String.format(
                        "La réduction (%.2f€) ne peut pas être supérieure au sous-total (%.2f€).",
                        controller.getReduction(), controller.getSubtotal()
                ));
                return;
            }

            // Commande sur place → table obligatoire
            if (!chkTakeAway.isChecked()) {
                if (cbTable.getSelectedIndex() < 0) {
                    showInfoPopup("Erreur", "Veuillez sélectionner une table pour une commande sur place.");
                    return;
                }

                controller.setTableByIndex(cbTable.getSelectedIndex());

                // Vérification capacité table → cohérence avec le contrôleur
                if (controller.getSelectedTable() != null &&
                        controller.getNumberOfPeople() > controller.getSelectedTable().getCapacity()) {
                    showInfoPopup("Erreur", "La table sélectionnée ne peut pas accueillir " +
                            controller.getNumberOfPeople() + " personne(s).");
                    return;
                }
            } else {
                controller.setTableByIndex(-1); // aucune table
            }

            // PAS de vérification si sur place → commande vide autorisée Mais pas emporté.
            if (chkTakeAway.isChecked() && controller.getTotal() <= 0) {
                showInfoPopup("Erreur", "Une commande à emporté ne peut pas être vide. Veuillez ajouter au moins un produit.");
                return;
            }

            showConfirmation(lblTotal.getText());
        });


        Button btnAnnuler = new Button("Annuler", controller::getDisplayOrder);

        panelButtons.addComponent(btnCommander);
        panelButtons.addComponent(btnAnnuler);
        root.addComponent(panelButtons);

        setComponent(root);
    }

    // MÉTHODE AJOUTÉE : Rafraîchit la table et le total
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

        lblTotal.setText(String.format("Sous-total : %.2f€ - Réduction : %.2f€ = Total : %.2f€",
                controller.getSubtotal(), controller.getReduction(), controller.getTotal()));
    }

    // MÉTHODE AJOUTÉE : Options Modifier/Supprimer un article existant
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
    // MÉTHODE SIMPLIFIÉE : Ne reçoit que l'article et l'index
    private void askQuantity(Product product, int itemIndex) { // CHANGEMENT DE SIGNATURE
        boolean isNew = itemIndex == -1;
        int initialQty = isNew ? 1 : controller.getOrderItem(itemIndex).getQuantity();

        BasicWindow popup = new BasicWindow("Quantité");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Quantité pour " + product.getName() + " :"));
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

                // --- Appel à l'utilitaire de rafraîchissement ---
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

        WindowBasedTextGUI gui = this.getTextGUI();
        gui.addWindowAndWait(popup);
    }

// ...

    // === POPUP confirmation ===
    private void showConfirmation(String summaryText) {
        BasicWindow popup = new BasicWindow("Confirmation");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Voulez-vous créer cette commande ?"));
        panel.addComponent(new EmptySpace());

        // Récupération des infos sélectionnées depuis le controller
        String client = controller.getSelectedClient() != null
                ? controller.formatClient(controller.getSelectedClient())
                : "-";
//        String table = controller.getSelectedTable() != null
//                ? controller.formatTable(controller.getSelectedTable())
//                : "-";
        String table = controller.isTakeAway()
                ? "(À emporter)"
                : (controller.getSelectedTable() != null ? controller.formatTable(controller.getSelectedTable()) : "-");

        String service = controller.getSelectedService() != null
                ? controller.formatService(controller.getSelectedService())
                : "-";
//        int people = controller.getNumberOfPeople();
        int people = controller.isTakeAway() ? 0 : controller.getNumberOfPeople();

        // Affichage des infos de la commande
        panel.addComponent(new Label("Client : " + client));
        panel.addComponent(new Label("Table : " + table));
        panel.addComponent(new Label("Service : " + service));
        if (!controller.isTakeAway()){
            panel.addComponent(new Label("Personnes effectives : " + people));
        }

        panel.addComponent(new EmptySpace());
        panel.addComponent(new Label(summaryText)); // Sous-total, réduction, total

        // Boutons
        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("Oui", () -> {
            controller.createOrder(null); // paiement = null
            controller.getDisplayOrder(); // afficher récap commande
            popup.close();

        }));
        buttons.addComponent(new Button("Non", popup::close));
        panel.addComponent(new EmptySpace());
        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));

        WindowBasedTextGUI gui = this.getTextGUI();
        gui.addWindowAndWait(popup);
    }

    // === Message générique ===
    private void showPopup(String title, String message) {
        BasicWindow popup = new BasicWindow(title);
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label(message));
        panel.addComponent(new EmptySpace());

        panel.addComponent(new Button("OK", () -> {
            popup.close(); // ferme la fenêtre proprement
            controller.getDisplayOrder(); //  puis navigue vers DisplayOrder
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
        panel.addComponent(new Button("OK", popup::close)); // pas de redirection

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));
        this.getTextGUI().addWindowAndWait(popup);
    }

}
