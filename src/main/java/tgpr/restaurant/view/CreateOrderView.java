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
    private ComboBox<String> cbTable;
    private TextBox txtPeople;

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
        cbTable = new ComboBox<>(controller.getTables().stream()
                .map(controller::formatTable).toList());
        panelInfos.addComponent(cbTable);

        panelInfos.addComponent(new Label("Service :"));
        ComboBox<String> cbService = new ComboBox<>(controller.getServices().stream()
                .map(controller::formatService).distinct().toList());
        panelInfos.addComponent(cbService);

        panelInfos.addComponent(new Label("À emporter :"));
        CheckBox chkTakeAway = new CheckBox();
        panelInfos.addComponent(chkTakeAway);


        panelInfos.addComponent(new Label("Nombre de personnes :"));
        txtPeople = new TextBox("1");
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


// Dans CreateOrderView.java (lignes 200-260 env.)

        Button btnCommander = new Button("Commander", () -> {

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
                    showInfoPopup("Erreur", "Veuillez sélectionner un service.");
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

                // --- 4. VALIDATION DU TEMPS ET DES SERVICES (Bug de votre collègue) ---
                var now = Global.getTime();
                var currentTime = now.toLocalTime();

                var javaDay = now.getDayOfWeek(); // Ex: TUESDAY
                var today = switch (javaDay) { // 'today' sera ex: Service.WeekDay.Mardi
                    case MONDAY -> tgpr.restaurant.model.Service.WeekDay.Lundi;
                    case TUESDAY -> tgpr.restaurant.model.Service.WeekDay.Mardi;
                    case WEDNESDAY -> tgpr.restaurant.model.Service.WeekDay.Mercredi;
                    case THURSDAY -> tgpr.restaurant.model.Service.WeekDay.Jeudi;
                    case FRIDAY -> tgpr.restaurant.model.Service.WeekDay.Vendredi;
                    case SATURDAY -> tgpr.restaurant.model.Service.WeekDay.Samedi;
                    case SUNDAY -> tgpr.restaurant.model.Service.WeekDay.Dimanche;
                };
                // Règle : Restaurant fermé (ClosingPeriod)
                for (tgpr.restaurant.model.ClosingPeriod period : tgpr.restaurant.model.ClosingPeriod.getAll()) {
                    if (!now.toLocalDate().isBefore(period.getStartDate()) && !now.toLocalDate().isAfter(period.getEndDate())) {
                        showInfoPopup("Restaurant Fermé", "Impossible de créer une commande. Le restaurant est fermé pour : " + period.getReason());
                        return;
                    }
                }

                // Règle : Service sélectionné correspond au jour
                if (controller.getSelectedService().getWeekDay() != today) {
                    showInfoPopup("Erreur de Service", "Le service '" + controller.getSelectedService().getName() +
                            "' n'est pas disponible aujourd'hui (" + today.name() + ").");
                    return;
                }

                // --- 5. VALIDATION SELON LE TYPE DE COMMANDE (Sur Place / À Emporter) ---
                if (!controller.isTakeAway()) {
                    // --- SUR PLACE ---
                    // Règle : Service doit être actif
                    boolean isActive = !currentTime.isBefore(controller.getSelectedService().getStartTime()) &&
                            !currentTime.isAfter(controller.getSelectedService().getEndTime());
                    if (!isActive) {
                        showInfoPopup("Restaurant Fermé", "Le service '" + controller.getSelectedService().getName() +
                                "' n'est pas actif actuellement. Commande sur place impossible.");
                        return;
                    }

                    // Règle : Table obligatoire
                    if (cbTable.getSelectedIndex() < 0) {
                        showInfoPopup("Erreur", "Veuillez sélectionner une table pour une commande sur place.");
                        return;
                    }
                    controller.setTableByIndex(cbTable.getSelectedIndex());

                    // Règle : Nb personnes > 0
                    if (peopleCount <= 0) {
                        showInfoPopup("Erreur", "Le nombre de personnes effectif doit être supérieur à zéro pour une commande sur place.");
                        return;
                    }

                    // Règle : Capacité table
                    if (controller.getSelectedTable() != null && peopleCount > controller.getSelectedTable().getCapacity()) {
                        showInfoPopup("Erreur", "La table sélectionnée ne peut pas accueillir " +
                                peopleCount + " personne(s).");
                        return;
                    }
                } else {
                    // --- À EMPORTER ---
                    // Règle : Service ne doit pas être terminé
                    if (currentTime.isAfter(controller.getSelectedService().getEndTime())) {
                        showInfoPopup("Restaurant Fermé", "Le service '" + controller.getSelectedService().getName() + "' est déjà terminé pour aujourd'hui.");
                        return;
                    }

                    // Règle : Commande vide interdite
                    if (controller.getOrderItems().isEmpty()) { // Note: getTotal() <= 0 est aussi valide
                        showInfoPopup("Erreur", "Une commande à emporter ne peut pas être vide. Veuillez ajouter au moins un produit.");
                        return;
                    }
                    controller.setTableByIndex(-1); // Force la table à null
                }

            } catch (NumberFormatException e) {
                showInfoPopup("Erreur", "Le nombre de personnes et la réduction doivent être des nombres valides.");
                return;
            } catch (Exception e) {
                // Attrape les erreurs imprévues (ex: NullPointer si getSelectedTable() est appelé trop tôt)
                showInfoPopup("Erreur Inattendue", e.getMessage());
                return;
            }

            // Si toutes les validations de la VUE passent -> Afficher la confirmation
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
        String table = controller.isTakeAway()
                ? "(À emporter)"
                : (controller.getSelectedTable() != null ? controller.formatTable(controller.getSelectedTable()) : "-");

        String service = controller.getSelectedService() != null
                ? controller.formatService(controller.getSelectedService())
                : "-";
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
            try {
                // Tente la création. Le contrôleur lève une exception (ex: IllegalStateException) si la validation échoue.
                Order newOrder = controller.createOrder(null);

                if (newOrder != null) {
                    // Succès : Ferme ce popup et appelle le popup de succès (qui gère la navigation)
                    popup.close();
                    showPopup("Succès", "Commande créée avec succès !");
                } else {
                    // Erreur de persistance (le contrôleur a retourné null et loggué l'erreur)
                    popup.close();
                }

            } catch (Exception e) {
                // Intercepte l'erreur de validation (ex: "commande vide")
                showInfoPopup("Erreur", e.getMessage()); // Affiche l'erreur dans l'application
                popup.close(); // Ferme le popup de confirmation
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
