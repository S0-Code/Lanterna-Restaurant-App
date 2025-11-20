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

    // CHAMPS D'INSTANCE
    private Table<String> orderTable;
    private Label lblTotal;
    private ComboBox<String> cbTable;
    private TextBox txtPeople;
    private ComboBox<String> cbClient;
    private ComboBox<String> cbService;
    private CheckBox chkTakeAway;
    private TextBox txtReduction;
    private Table<String> productsTable;


    public CreateOrderView(CreateOrderController controller) {
        super("Créer une commande - Date : " + Global.getFormattedTime());
        this.controller = controller;

        // --- Fond principal ---
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 25));

        // --- Contenu principal ---
        Panel root = new Panel(new LinearLayout(Direction.VERTICAL));
        root.setPreferredSize(new TerminalSize(100, 25));
        root.withBorder(Borders.singleLine("Nouvelle commande"));
        background.addComponent(root, BorderLayout.Location.CENTER);
        setComponent(background);
        new EmptySpace().addTo(root);

        // =========================================================================
        // I. INITIALISATION DES COMPOSANTS
        // =========================================================================

        // --- Informations de la commande ---
        root.addComponent(new Label("Informations de la commande :"));
        Panel panelInfos = new Panel(new GridLayout(2));
        new EmptySpace().addTo(root);

        panelInfos.addComponent(new Label("Client :"));
        cbClient = new ComboBox<>(controller.getClients().stream()
                .map(controller::formatClient).toList());
        panelInfos.addComponent(cbClient);

        panelInfos.addComponent(new Label("Table :"));
        cbTable = new ComboBox<>(controller.getTables().stream()
                .map(controller::formatTable).toList());
        panelInfos.addComponent(cbTable);

        panelInfos.addComponent(new Label("Service :"));
        var services = controller.getServices(); // Récupère la liste (filtrée par le contrôleur)

        cbService = new ComboBox<>(services.stream()
                .map(controller::formatService).toList());

        if (services.isEmpty()) {
            cbService.setEnabled(false); // Griser la ComboBox
            panelInfos.addComponent(cbService); // Ajoute la ComboBox grisée

            // AJOUTE LE MESSAGE D'ERREUR (visible immédiatement)
            Label lblServiceError = new Label("Restaurant fermé aujourd'hui.")
                    .setForegroundColor(TextColor.ANSI.RED)
                    .setLayoutData(GridLayout.createLayoutData(
                            GridLayout.Alignment.BEGINNING,
                            GridLayout.Alignment.CENTER,
                            true, false, 2, 1));
            root.addComponent(lblServiceError);
        } else {
            panelInfos.addComponent(cbService); // Ajoute la ComboBox si services disponibles
        }

        panelInfos.addComponent(new Label("À emporter :"));
        chkTakeAway = new CheckBox();
        panelInfos.addComponent(chkTakeAway);

        panelInfos.addComponent(new Label("Nombre de personnes :"));
        txtPeople = new TextBox("1");
        panelInfos.addComponent(txtPeople);

        panelInfos.addComponent(new Label("Réduction (€) :"));
        txtReduction = new TextBox(String.valueOf(controller.getReduction()));
        panelInfos.addComponent(txtReduction);

        root.addComponent(panelInfos);

        // --- Produits disponibles ---
        root.addComponent(new EmptySpace());
        root.addComponent(new Label("Produits disponibles :"));
        new EmptySpace().addTo(root);

        productsTable = new Table<>("Nom", "Type", "Description", "Prix (€)");
        controller.getAvailableProducts().forEach(p ->
                productsTable.getTableModel().addRow(
                        p.getName(),
                        p.getType().name(),
                        p.getDescription(),
                        String.format("%.2f", p.getPrice()))
        );
        root.addComponent(productsTable);

        // --- Articles de la commande ---
        root.addComponent(new EmptySpace());
        root.addComponent(new Label("Articles de la commande :"));

        orderTable = new Table<>("Type", "Produit", "Quantité", "Prix unitaire", "Total");
        root.addComponent(orderTable);

        lblTotal = new Label("Sous-total : 0.00€ - Réduction : 0.00€ = Total : 0.00€");
        lblTotal.setLayoutData(Layouts.LINEAR_CENTER);
        lblTotal.setForegroundColor(TextColor.ANSI.GREEN);
        root.addComponent(lblTotal);

        refreshOrderDisplay(); // Remplissage initial

        // --- Boutons bas de page ---
        root.addComponent(new EmptySpace());
        Panel panelButtons = new Panel(new LinearLayout(Direction.HORIZONTAL));

        Button btnCommander = new Button("Commander", this::onCommanderClick); // Appel de la méthode
        Button btnAnnuler = new Button("Annuler", controller::getDisplayOrder);

        panelButtons.addComponent(btnCommander);
        panelButtons.addComponent(btnAnnuler);
        root.addComponent(panelButtons);

        // =========================================================================
        // II. CONFIGURATION DES ÉCOUTEURS (LISTENERS)
        // =========================================================================
        setupListeners();
    }

    /**
     * Méthode privée pour regrouper la logique de validation et d'action
     * lors du clic sur le bouton "Commander".
     */
    private void onCommanderClick() {
        try {
            // --- 1. LECTURE & VÉRIFICATION DE SAISIE (FORMAT) ---
            int peopleCount = Integer.parseInt(txtPeople.getText());
            double reduction = Double.parseDouble(txtReduction.getText());

            // --- 2. TRANSMISSION DES DONNÉES AU CONTRÔLEUR ---
            controller.setClientByIndex(cbClient.getSelectedIndex());
            controller.setServiceByIndex(cbService.getSelectedIndex());
            controller.setTakeAway(chkTakeAway.isChecked());
            controller.setNumberOfPeople(peopleCount);
            controller.setReduction(reduction);

            // --- 3. VÉRIFICATIONS MÉTIER IMMÉDIATES (UX) ---

            // Client et Service sélectionnés
            if (controller.getSelectedClient() == null) {
                showInfoPopup("Erreur", "Veuillez sélectionner un client.");
                return;
            }
            if (controller.getSelectedService() == null) {
                showInfoPopup("Erreur", "Aucun service n'est disponible (restaurant fermé).");
                return;
            }

            // VÉRIFICATION RÉDUCTION NÉGATIVE
            if (reduction < 0) {
                showInfoPopup("Erreur", "La réduction ne peut pas être négative.");
                return;
            }

            // Réduction valide
            if (controller.getReduction() > controller.getSubtotal()) {
                showInfoPopup("Erreur", String.format(
                        "La réduction (%.2f€) ne peut pas être supérieure au sous-total (%.2f€).",
                        controller.getReduction(), controller.getSubtotal()
                ));
                return;
            }

            // --- 4. VALIDATION DU TEMPS ET DES SERVICES ---
            var now = Global.getTime();
            var currentTime = now.toLocalTime();

            // --- 5. VALIDATION SELON LE TYPE DE COMMANDE (Sur Place / À Emporter) ---
            if (!controller.isTakeAway()) {
                // --- SUR PLACE ---
                boolean isActive = !currentTime.isBefore(controller.getSelectedService().getStartTime()) &&
                        !currentTime.isAfter(controller.getSelectedService().getEndTime());
                if (!isActive) {
                    showInfoPopup("Restaurant Fermé", "Le service '" + controller.getSelectedService().getName() +
                            "' n'est pas actif actuellement. Commande sur place impossible.");
                    return;
                }

                if (cbTable.getSelectedIndex() < 0) {
                    showInfoPopup("Erreur", "Veuillez sélectionner une table pour une commande sur place.");
                    return;
                }
                controller.setTableByIndex(cbTable.getSelectedIndex());

                if (peopleCount <= 0) {
                    showInfoPopup("Erreur", "Le nombre de personnes effectif doit être supérieur à zéro pour une commande sur place.");
                    return;
                }

                if (controller.getSelectedTable() != null && peopleCount > controller.getSelectedTable().getCapacity()) {
                    showInfoPopup("Erreur", "La table sélectionnée ne peut pas accueillir " +
                            peopleCount + " personne(s).");
                    return;
                }

                int minPeople = controller.getSelectedTable().getCapacity() - 1;
                if (minPeople > 0 && peopleCount < minPeople) {
                    showInfoPopup("Erreur de capacité", "Le nombre de personnes (" + peopleCount +
                            ") est inférieur au minimum requis (" + minPeople + ") pour cette table.");
                    return;
                }
            } else {
                // --- À EMPORTER ---
                if (currentTime.isAfter(controller.getSelectedService().getEndTime())) {
                    showInfoPopup("Restaurant Fermé", "Le service '" + controller.getSelectedService().getName() + "' est déjà terminé pour aujourd'hui.");
                    return;
                }

                if (controller.getOrderItems().isEmpty()) {
                    showInfoPopup("Erreur", "Une commande à emporter ne peut pas être vide. Veuillez ajouter au moins un produit.");
                    return;
                }
                controller.setTableByIndex(-1);
            }

        } catch (NumberFormatException e) {
            showInfoPopup("Erreur", "Le nombre de personnes et la réduction doivent être des nombres valides.");
            return;
        } catch (Exception e) {
            showInfoPopup("Erreur Inattendue", e.getMessage());
            return;
        }

        // Si toutes les validations de la VUE passent -> Afficher la confirmation
        showConfirmation(lblTotal.getText());
    }

    /**
     * Méthode privée pour regrouper tous les écouteurs d'événements (listeners).
     */
    private void setupListeners() {
        // Écouteur pour la réduction
        txtReduction.setTextChangeListener((newText, changedAction) -> {
            try {
                double newReduction = Double.parseDouble(newText);
                controller.setReduction(newReduction);
                refreshOrderDisplay();
            } catch (NumberFormatException e) {
                // Ignore
            }
        });

        // Écouteur pour "À emporter" (gère table et nb personnes)
        chkTakeAway.addListener((checked) -> {
            if (checked) {
                cbTable.setSelectedItem(null);
                cbTable.setEnabled(false);
                controller.setTableByIndex(-1);
                txtPeople.setText("0");
                txtPeople.setEnabled(false);
            } else {
                cbTable.setEnabled(true);
                txtPeople.setEnabled(true);
                if (txtPeople.getText().trim().equals("0")) {
                    txtPeople.setText("1");
                }
                cbService.setEnabled(true); // Réactiver le service
            }
            controller.setTakeAway(checked);
        });

        // Écouteur pour l'ajout de produit
        productsTable.setSelectAction(() -> {
            int selected = productsTable.getSelectedRow();
            if (selected >= 0) {
                Product p = controller.getAvailableProducts().get(selected);
                askQuantity(p, -1);
            }
        });

        // Écouteur pour modifier/supprimer un article
        orderTable.setSelectAction(() -> {
            int selected = orderTable.getSelectedRow();
            if (selected >= 0) {
                showEditDeleteOptions(selected);
            }
        });
    }

    // =========================================================================
    // III. MÉTHODES UTILITAIRES (Popups, Rafraîchissement)
    // =========================================================================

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

    private void showEditDeleteOptions(int itemIndex) {
        OrderItem item = controller.getOrderItem(itemIndex);
        if (item == null) return;

        BasicWindow popup = new BasicWindow("Action pour " + item.getProduct().getName());
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Que voulez-vous faire avec " + item.getProduct().getName() + " ?"));

        Panel btns = new Panel(new LinearLayout(Direction.HORIZONTAL));

        btns.addComponent(new Button("Modifier quantité", () -> {
            popup.close();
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

    private void askQuantity(Product product, int itemIndex) {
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

                if (qty <= 0) {
                    showInfoPopup("Erreur", "La quantité doit être supérieure à zéro.");
                    return; // Stoppe l'exécution
                }

                if (isNew) {
                    controller.addProduct(product, qty);
                } else {
                    controller.updateProductQuantity(itemIndex, qty);
                }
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

    private void showConfirmation(String summaryText) {
        BasicWindow popup = new BasicWindow("Confirmation");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Voulez-vous créer cette commande ?"));
        panel.addComponent(new EmptySpace());

        String client = controller.getSelectedClient() != null
                ? controller.formatClient(controller.getSelectedClient())
                : "-";
        String table = controller.isTakeAway()
                ? "(À emporter)"
                : (controller.getSelectedTable() != null ? controller.formatTable(controller.getSelectedTable()) : "-");
        String service = controller.getSelectedService() != null
                ? controller.formatService(controller.getSelectedService())
                : "-";
        int people = controller.isTakeAway() ? 0 : controller.getNumberOfPeople();

        panel.addComponent(new Label("Client : " + client));
        panel.addComponent(new Label("Table : " + table));
        panel.addComponent(new Label("Service : " + service));
        if (!controller.isTakeAway()){
            panel.addComponent(new Label("Personnes effectives : " + people));
        }

        panel.addComponent(new EmptySpace());
        panel.addComponent(new Label(summaryText));

        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(new Button("Oui", () -> {
            Order newOrder = controller.createOrder(null); // paiement = null

            if (newOrder != null) {
                // Succès
                popup.close();
                showPopup("Succès", "Commande créée avec succès !");
            } else {
                // Échec (le contrôleur a retourné null)
                popup.close();
                // Affiche une erreur générique. L'erreur réelle est dans la console (log).
                showInfoPopup("Erreur", "La commande n'a pas pu être créée. (Vérifiez la console pour les détails)");
            }
        }));
        buttons.addComponent(new Button("Non", popup::close));
        panel.addComponent(new EmptySpace());
        panel.addComponent(buttons);

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));

        WindowBasedTextGUI gui = this.getTextGUI();
        gui.addWindowAndWait(popup);
    }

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
}