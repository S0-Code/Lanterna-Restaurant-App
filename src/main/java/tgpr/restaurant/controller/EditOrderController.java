package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.EditOrderView;

import java.util.ArrayList;
import java.util.List;

public class EditOrderController extends Controller<EditOrderView> {

    private Order currentOrder;
    private final List<OrderItem> orderItems = new ArrayList<>();
    private User selectedClient;
    private Table selectedTable;
    private Service selectedService;
    private boolean takeAway;
    private int numberOfPeople;
    private double reduction;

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

    // === Getters pour la vue ===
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

    // === Vérification des droits d’accès ===
    private void checkAccessRights() {
        var user = Security.getLoggedUser();

        if (user == null) {
            showError("Erreur", "Aucun utilisateur connecté.");
            navigateTo(new HomeController());
            return;
        }

        // Si c’est un client → consultation seule
        if (user.getRole() == User.Role.Client) {
            getView().showInfo("Mode consultation", "Vous consultez cette commande en lecture seule.");
            // (on désactivera les boutons dans la vue)
        }
        // Si c’est un employé ou boss → modification autorisée
        else if (user.getRole() == User.Role.Employee || user.getRole() == User.Role.Boss) {
            System.out.println("✅ Accès accordé : modification autorisée.");
        }
        else {
            showError("Accès refusé", "Votre rôle ne permet pas d’accéder à cette page.");
            navigateTo(new DisplayOrderController());
        }
    }


    public User getSelectedClient() { return selectedClient; }
    public Table getSelectedTable() { return selectedTable; }
    public Service getSelectedService() { return selectedService; }
    public boolean isTakeAway() { return takeAway; }
    public int getNumberOfPeople() { return numberOfPeople; }
    public double getReduction() { return reduction; }
    public List<OrderItem> getOrderItems() { return orderItems; }

    // === Sélections depuis la vue ===
    public void setClientByIndex(int index) {
        if (index >= 0 && index < getClients().size())
            selectedClient = getClients().get(index);
    }

    public void setTableByIndex(int index) {
        if (index >= 0 && index < getTables().size())
            selectedTable = getTables().get(index);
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

    // === Gestion des produits ===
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

    public double getSubtotal() {
        return orderItems.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
    }

    public double getTotal() {
        return Math.max(0, getSubtotal() - reduction);
    }

    // === Mise à jour de la commande ===
    public Order updateOrder() {
        try {
            if (!Security.hasRole(User.Role.Employee, User.Role.Boss)) {
                throw new SecurityException("Vous n’avez pas les droits pour modifier une commande.");
            }

            if (selectedClient == null)
                throw new IllegalStateException("Aucun client sélectionné !");
            if (selectedService == null)
                throw new IllegalStateException("Aucun service sélectionné !");
            if (orderItems.isEmpty())
                throw new IllegalStateException("Aucun article dans la commande !");

            currentOrder.setClientId(selectedClient.getId());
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
            return currentOrder;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la modification de la commande : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // === Navigation ===
    public void getDisplayOrder() {
        navigateTo(new DisplayOrderController());
    }


    @Override
    public EditOrderView getView() {
        return new EditOrderView(this);
    }

    public void deleteOrder() {

        var user = Security.getLoggedUser();
        if (user == null) {
            showError("Erreur", "Aucun utilisateur connecté.");
            return;
        }

        boolean isPaid = (currentOrder.getPaymentMethod() != null);

        // Vérification des droits
        if (user.getRole() == User.Role.Client) {
            showError("Accès refusé", "Un client ne peut pas supprimer une commande.");
            return;
        }

        if (user.getRole() == User.Role.Employee && !isPaid) {
            showError("Accès refusé", "Un employé ne peut supprimer qu'une commande déjà payée.");
            return;
        }

        // Ici → Employé (commande payée) ou Patron → OK
        getView().showCancelConfirmation(currentOrder);
    }


}
