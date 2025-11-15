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
    private ComboBox<String> cbTable;
    private TextBox txtPeople;

    public EditOrderView(EditOrderController controller) {
        super("Modifier une commande");
        this.controller = controller;

        // --- Fond principal ---
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 25));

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
        cbTable = new ComboBox<>(controller.getTables().stream()
                .map(t -> "Table " + t.getId() + " (" + t.getCapacity() + " places)").toList());

        // Si la commande est initialement à emporter, on vide la sélection.
        if (controller.isTakeAway()) {
            cbTable.setSelectedItem(null); // Force l'état visuel à rien
            cbTable.setEnabled(false);     // Et la désactive par sécurité
        } else if (controller.getSelectedTable() != null) {
            cbTable.setSelectedItem("Table " + controller.getSelectedTable().getId() + " (" + controller.getSelectedTable().getCapacity() + " places)");
        }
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

//  Quand on coche "À emporter", on désactive la sélection de table
        chkTakeAway.addListener((checked) -> {

            // CRITIQUE : Informe le contrôleur immédiatement de l'état de takeAway
            controller.setTakeAway(checked);

            if (checked) {
                // --- MODE "À EMPORTER" ---

                cbTable.setSelectedItem(null);   // vide la sélection
                cbTable.setEnabled(false);       // grise la comboBox
                controller.setTableByIndex(-1);  // envoie null côté controller

                // Gère le nombre de personnes (NOUVEAU)
                txtPeople.setText("0");
                txtPeople.setEnabled(false);

            } else {
                // --- MODE "SUR PLACE" ---

                cbTable.setEnabled(true);        // réactive si décoché

                // Gère le nombre de personnes
                txtPeople.setEnabled(true);
                // Si la valeur est 0 (venant de takeAway), on la corrige à 1 pour la validation métier
                if (txtPeople.getText().trim().equals("0")) {
                    txtPeople.setText("1");
                }
            }
        });

        // --- Nombre de personnes ---
        panelInfos.addComponent(new Label("Nombre de personnes :"));
        txtPeople = new TextBox(String.valueOf(controller.getNumberOfPeople()));
        panelInfos.addComponent(txtPeople);
        if (controller.isTakeAway()) {
            txtPeople.setEnabled(false);
        }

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

            // Tenter de lire les données et valider les formats (Nombre de personnes / Réduction)
            try {

                // 1. LECTURE ET VÉRIFICATION DE LA SAISIE NUMÉRIQUE
                int peopleCount = Integer.parseInt(txtPeople.getText());
                double reduction = Double.parseDouble(txtReduction.getText());

                // 2. TRANSMISSION DES DONNÉES DE BASE AU CONTRÔLEUR
                controller.setClientByIndex(cbClient.getSelectedIndex());
                controller.setServiceByIndex(cbService.getSelectedIndex());
                controller.setTakeAway(chkTakeAway.isChecked());
                controller.setNumberOfPeople(peopleCount);
                controller.setReduction(reduction);


                // --- VÉRIFICATIONS RÈGLES MÉTIER ET COHÉRENCE (Affichage immédiat) ---

                // VÉRIF. RÈGLE 1 : Client / Service sélectionné (simplification UX)
                if (controller.getSelectedClient() == null || controller.getSelectedService() == null) {
                    showError("Erreur de sélection", "Veuillez sélectionner un client et un service.");
                    return;
                }

                // AJOUT : VÉRIFICATION RÉDUCTION NÉGATIVE
                if (reduction < 0) {
                    showError("Erreur", "La réduction ne peut pas être négative.");
                    return;
                }

                // VÉRIF. RÈGLE 2 : Réduction vs Sous-total (pour éviter Total négatif)
                if (controller.getReduction() > controller.getSubtotal()) {
                    showError("Erreur de réduction", String.format(
                            "La réduction (%.2f€) ne peut pas être supérieure au sous-total (%.2f€).",
                            controller.getReduction(), controller.getSubtotal()
                    ));
                    return;
                }

                // VÉRIF. RÈGLE 3 : COMMANDE SUR PLACE DOIT AVOIR UNE TABLE ET AU MOINS 1 PERSONNE
                if (!controller.isTakeAway()) { // Si mode Sur Place
                    int selectedTableIndex = cbTable.getSelectedIndex();

                    // VÉRIF. 3a : Table sélectionnée obligatoire
                    if (selectedTableIndex < 0) {
                        showError("Erreur de sélection", "Veuillez sélectionner une table pour une commande sur place.");
                        return;
                    }
                    // Si valide, on envoie l'index au contrôleur (si non fait par l'écouteur)
                    controller.setTableByIndex(selectedTableIndex);

                    // VÉRIF. 3b : Nb personnes > 0
                    if (peopleCount <= 0) {
                        showError("Erreur de validation", "Le nombre de personnes effectif doit être supérieur à zéro pour une commande sur place.");
                        return;
                    }

                    // VÉRIF. 3c : Capacité de la table Max
                    if (peopleCount > controller.getSelectedTable().getCapacity()) {
                        showError("Erreur de capacité", "Le nombre de personnes (" + peopleCount +
                                ") dépasse la capacité de la table sélectionnée (" + controller.getSelectedTable().getCapacity() + ").");
                        return;
                    }

                    // VÉRIF. 3d : Capacité de la table minimum (Capacité - 1)
                    int minPeople = controller.getSelectedTable().getCapacity() - 1;
                    if (minPeople > 0 && peopleCount < minPeople) {
                        showError("Erreur de capacité", "Le nombre de personnes (" + peopleCount +
                                ") est inférieur au minimum requis (" + minPeople + ") pour cette table.");
                        return;
                    }

                } else {
                    // VÉRIF. RÈGLE 4 : À EMPORTER NE PEUT PAS ÊTRE VIDE
                    if (controller.getOrderItems().isEmpty()) {
                        showError("Erreur de validation", "Une commande à emporter doit contenir au moins un article.");
                        return;
                    }
                    // S'assurer que le contrôleur a bien la table à null (déjà fait par l'écouteur chkTakeAway)
                    controller.setTableByIndex(-1);
                }

            } catch (NumberFormatException e) {
                // Capturé ici pour les formats numériques invalides
                showError("Erreur de saisie", "Le nombre de personnes et la réduction doivent être des nombres valides.");
                return;
            } catch (Exception e) {
                // Interception des erreurs inattendues de type NullPointerException si un getter est appelé avant le set
                showError("Erreur", "Une erreur inattendue lors de la préparation : " + e.getMessage());
                return;
            }

            // Si tout est valide, on procède à la confirmation.
            // Le try-catch de showConfirmation gérera la validation finale du contrôleur (Security/DB).
            showConfirmation(lblTotal.getText());
        });

        Button btnSupprimer = new Button("Supprimer", () -> {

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
                if (qty <= 0) {
                    showError("Erreur", "La quantité doit être supérieure à zéro.");
                    return; // Stoppe l'exécution
                }

                if (isNew) {
                    controller.addProduct(product, qty);
                } else {
                    controller.updateProductQuantity(itemIndex, qty);
                }

                // Rafraîchir l'affichage
                refreshOrderDisplay();
                popup.close();
            } catch (NumberFormatException e) {
                showError("Erreur", "Quantité invalide !");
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
            this.close();
            controller.getDisplayOrder();
        }));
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