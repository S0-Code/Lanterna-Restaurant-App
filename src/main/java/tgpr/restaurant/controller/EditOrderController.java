package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.EditOrderView;

import java.util.ArrayList;
import java.util.List;

public class EditOrderController extends Controller<EditOrderView> {

    // =========================================================================
    // I. PROPRIÉTÉS (Variables d'état de la commande)
    // =========================================================================

    private Order currentOrder;
    private final List<OrderItem> orderItems = new ArrayList<>();

    // État modifiable de la commande
    private User selectedClient;
    private Table selectedTable;
    private Service selectedService;
    private boolean takeAway;
    private int numberOfPeople;
    private double reduction;

    // =========================================================================
    // II. INITIALISATION & CHARGEMENT
    // =========================================================================

    // === Constructeur appelé depuis DisplayOrder ===
    public EditOrderController(int orderId) {
        loadOrder(orderId);          // Charge la commande
        checkAccessRights();         // Vérifie le rôle de l'utilisateur
    }

    // === Chargement de la commande existante ===
    public void loadOrder(int orderId) {
        currentOrder = Order.getByKey(orderId);
        if (currentOrder == null)
            throw new IllegalStateException("Commande introuvable.");

        selectedClient = currentOrder.getClient();
        selectedTable = currentOrder.getTable();
        selectedService = currentOrder.getService();
        takeAway = currentOrder.getTakeAway();
        numberOfPeople = currentOrder.getEffectivePeopleCount();
        reduction = currentOrder.getDiscount() != null ? currentOrder.getDiscount() : 0.0;

        orderItems.clear();
        orderItems.addAll(currentOrder.getOrderItems());
    }

    // === Vérification des droits d’accès ===
    private void checkAccessRights() {
        var user = Security.getLoggedUser();

        if (user == null) {
            showError("Erreur", "Aucun utilisateur connecté.");
            navigateTo(new LoginController());
            return;
        }

// VÉRIFICATION DE SÉCURITÉ : Paiement
        if (currentOrder.getPaymentMethod() != null) {
            // Pour être sûr, redirigeons si c'est payé.
            showError("Accès refusé", "Cette commande a déjà été payée et ne peut pas être modifiée.");
            getDisplayOrder();
        }
        // Si c’est un employé ou boss → modification autorisée
        else if (user.getRole() == User.Role.Employee || user.getRole() == User.Role.Boss) {
            System.out.println("✅ Accès accordé : modification autorisée.");
        }
        else {
            showError("Accès refusé", "Votre rôle ne permet pas d’accéder à cette page.");
            getDisplayOrder();
        }
    }


    // =========================================================================
    // III. ACCÈS AUX DONNÉES DE RÉFÉRENCE (Getters pour les listes statiques)
    // =========================================================================

    public List<User> getClients() {
        return User.getAll().stream()
                .filter(u -> u.getRole() == User.Role.Client)
                .toList();
    }

    public List<Table> getTables() {
        return Table.getAll();
    }

    public List<Service> getServices() {
        return Service.getAll();
    }

    public List<Product> getAvailableProducts() {
        return Product.getAll().stream()
                .filter(p -> !p.getArchived())
                .toList();
    }


    // =========================================================================
    // IV. ACCÈS & MODIFICATION DE L'ÉTAT (Getters/Setters pour la commande)
    // =========================================================================

    // --- Getters de l'état ---
    public Order getCurrentOrder() { return currentOrder; }
    public User getSelectedClient() { return selectedClient; }
    public Table getSelectedTable() { return selectedTable; }
    public Service getSelectedService() { return selectedService; }
    public boolean isTakeAway() { return takeAway; }
    public int getNumberOfPeople() { return numberOfPeople; }
    public double getReduction() { return reduction; }
    public List<OrderItem> getOrderItems() { return orderItems; }

    // --- Setters de l'état (Sélections depuis la vue) ---
    public void setClientByIndex(int index) {
        if (index >= 0 && index < getClients().size())
            selectedClient = getClients().get(index);
    }

    public void setTableByIndex(int index) {
        if (index >= 0 && index < getTables().size())
            selectedTable = getTables().get(index);
        else
            selectedTable = null; // Gère l'index -1 (pas de table)
    }

    public void setServiceByIndex(int index) {
        if (index >= 0 && index < getServices().size())
            selectedService = getServices().get(index);
    }

    public void setTakeAway(boolean takeAway) {
        this.takeAway = takeAway;
    }

    public void setNumberOfPeople(int count) {
        this.numberOfPeople = count;
    }

    public void setReduction(double reduction) {
        if (reduction >= 0) {
            this.reduction = reduction;
        } else {
            this.reduction = 0;
        }
    }

    // =========================================================================
    // V. LOGIQUE MÉTIER DE LA COMMANDE (Calculs & Manipulation d'articles)
    // =========================================================================

    // --- Gestion des produits ---
    public void addProduct(Product product, int quantity) {
        var existing = orderItems.stream()
                .filter(i -> i.getProductId() == product.getId())
                .findFirst();

        if (existing.isPresent()) {
            var item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            var item = new OrderItem();
            item.setOrderId(currentOrder.getId());
            item.setProductId(product.getId());
            item.setQuantity(quantity);
            item.setPrice(product.getPrice());
            orderItems.add(item);
        }
    }

    public void updateProductQuantity(int itemIndex, int newQuantity) {
        if (itemIndex >= 0 && itemIndex < orderItems.size()) {
            OrderItem item = orderItems.get(itemIndex);
            item.setQuantity(newQuantity);

            // Supprimer l'article si la quantité est nulle ou négative
            if (item.getQuantity() <= 0) {
                orderItems.remove(itemIndex);
            }
        }
    }

    public void removeProduct(int itemIndex) {
        if (itemIndex >= 0 && itemIndex < orderItems.size()) {
            orderItems.remove(itemIndex);
        }
    }

    public OrderItem getOrderItem(int itemIndex) {
        if (itemIndex >= 0 && itemIndex < orderItems.size()) {
            return orderItems.get(itemIndex);
        }
        return null;
    }

    // --- Calculs ---
    public double getSubtotal() {
        return orderItems.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
    }

    public double getTotal() {
        return Math.max(0, getSubtotal() - reduction);
    }


    // =========================================================================
    // VI. ACTIONS DE PERSISTANCE & NAVIGATION
    // =========================================================================

    // === Mise à jour de la commande ===
    public void updateOrder() {
        try {

            // VERIFICATIONS MÉTIER (maintenues ici pour la couche de débogage finale)
            if (selectedClient == null)
                throw new IllegalStateException("Aucun client sélectionné !");
            if (selectedService == null)
                throw new IllegalStateException("Aucun service sélectionné !");

            if (takeAway && orderItems.isEmpty())
                throw new IllegalStateException("Une commande à emporter doit contenir au moins un article !");
            if (!takeAway && numberOfPeople <= 0)
                throw new IllegalStateException("Le nombre de personnes effectif doit être supérieur à zéro pour une commande sur place.");

            if (takeAway) {
                if (selectedTable != null)
                    throw new IllegalStateException("Une commande à emporter ne peut pas être associée à une table.");
            } else {
                if (selectedTable == null)
                    throw new IllegalStateException("Une commande sur place doit être associée à une table.");
                if (numberOfPeople > selectedTable.getCapacity())
                    throw new IllegalStateException("Le nombre de personnes (" + numberOfPeople +
                            ") dépasse la capacité de la table sélectionnée (" + selectedTable.getCapacity() + ").");


                int minPeople = selectedTable.getCapacity() - 1;
                if (minPeople > 0 && numberOfPeople < minPeople) {
                    throw new IllegalStateException(
                            "Le nombre de personnes (" + numberOfPeople + ") est inférieur au minimum requis (" + minPeople + ") pour cette table."
                    );
                }
            }
            if (getReduction() > getSubtotal()) {
                throw new IllegalStateException(String.format(
                        "La réduction (%.2f€) ne peut pas être supérieure au sous-total (%.2f€).",
                        getReduction(), getSubtotal()
                ));
            }


            // PERSISTANCE DB
            currentOrder.setClientId(selectedClient.getId());
            // Utiliser selectedTable pour obtenir l'ID, qui peut être null si takeAway est true.
            currentOrder.setTableId(selectedTable != null ? selectedTable.getId() : null);
            currentOrder.setTakeAway(takeAway);
            currentOrder.setServiceId(selectedService.getId());
            currentOrder.setEffectivePeopleCount(numberOfPeople);
            currentOrder.setDiscount(reduction);
            currentOrder.save();

            // Supprime les anciens articles puis réinsère les nouveaux
            for (OrderItem oldItem : currentOrder.getOrderItems()) {
                oldItem.delete();
            }
            for (OrderItem newItem : orderItems) {
                newItem.setOrderId(currentOrder.getId());
                newItem.save();
            }

            System.out.println("✅ Commande mise à jour avec succès !");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la modification de la commande : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // === Action de suppression ===
    public void deleteOrder() {

        boolean isPaid = (currentOrder.getPaymentMethod() != null);

        // RÈGLE D'ACCÈS : Suppression interdite si payée
        if ( isPaid) {
            showError("Accès refusé", "Une commande payée ne paut pas être supprimée.");
        }

    }

    // === Navigation ===
    public void getDisplayOrder() {
        DisplayOrderController.goToGoodDisplayOrderView();
    }

    @Override
    public EditOrderView getView() {
        return new EditOrderView(this);
    }
}