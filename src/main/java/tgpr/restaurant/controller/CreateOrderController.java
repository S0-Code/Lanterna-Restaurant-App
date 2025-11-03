package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.CreateOrderView;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderController extends Controller<CreateOrderView> {

    private final List<OrderItem> orderItems = new ArrayList<>();
    private double reduction = 5.0; // valeur par défaut
    private User selectedClient;
    private Table selectedTable;
    private Service selectedService;
    private boolean takeAway;
    private int numberOfPeople;

    // === Chargement des données ===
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

    // === Formatages pour affichage ===
    public String formatClient(User c) {
        return c.getLastName() + ", " + c.getFirstName();
    }

    public String formatTable(Table t) {
        return "Table " + t.getId() + " (" + t.getCapacity() + " places)";
    }

    public String formatService(Service s) {
        return s.getName();
    }

    // === Sélection par index depuis la vue ===
    public void setClientByIndex(int index) {
        if (index >= 0 && index < getClients().size()) {
            selectedClient = getClients().get(index);
        }
    }

    public void setTableByIndex(int index) {
        if (index >= 0 && index < getTables().size()) {
            selectedTable = getTables().get(index);
        }
    }

    public void setServiceByIndex(int index) {
        if (index >= 0 && index < getServices().size()) {
            selectedService = getServices().get(index);
        }
    }

    public void setTakeAway(boolean takeAway) {
        this.takeAway = takeAway;
    }

    public void setNumberOfPeople(int count) {
        this.numberOfPeople = count;
    }

    public double getReduction() {
        return reduction;
    }

    // --- Getters pour les variables sélectionnées ---
    public User getSelectedClient() {
        return selectedClient;
    }

    public Table getSelectedTable() {
        return selectedTable;
    }

    public Service getSelectedService() {
        return selectedService;
    }

    public int getNumberOfPeople() {
        return numberOfPeople;
    }


    // === Gestion des produits de commande ===
    public void addProduct(Product product, int quantity) {
        var existing = orderItems.stream()
                .filter(i -> i.getProductId() == product.getId())
                .findFirst();

        if (existing.isPresent()) {
            OrderItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            OrderItem item = new OrderItem();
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

    // === Création de la commande ===
    public Order createOrder(Order.PaymentMethod paymentMethod) {
        try {
            // --- Vérifications avant création ---
            if (selectedClient == null)
                throw new IllegalStateException("Aucun client sélectionné !");
            if (selectedService == null)
                throw new IllegalStateException("Aucun service sélectionné !");
            if (orderItems.isEmpty())
                throw new IllegalStateException("Aucun article dans la commande !");
            if (paymentMethod == null)
                throw new IllegalStateException("Méthode de paiement non choisie !");

            // --- Création de la commande ---
            Order order = new Order();
            order.setOrderDate(Global.getTime().toLocalDate());
            order.setClientId(selectedClient.getId());
            order.setTableId(selectedTable != null ? selectedTable.getId() : null);
            order.setTakeAway(takeAway);
            order.setOnline(false);
            order.setServiceId(selectedService.getId());
            order.setEmployeeId(Security.isLogged() ? Security.getLoggedUser().getId() : null);
            order.setReservationId(null);
            order.setEffectivePeopleCount(numberOfPeople);
            order.setDiscount(reduction);
            order.setPaymentMethod(paymentMethod);

            // --- Sauvegarde ---
            System.out.println("➡️ Enregistrement de la commande...");
            order.save();
            System.out.println("✅ Commande enregistrée avec ID : " + order.getId());

            // --- Enregistrement des articles ---
            for (OrderItem item : orderItems) {
                item.setOrderId(order.getId());
                item.save();
                System.out.printf("   ➕ Article ajouté : %s x%d (%.2f €)%n",
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice());
            }

            System.out.println("💾 Commande complète enregistrée avec succès !");
            return order;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la création de la commande : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


    @Override
    public CreateOrderView getView() {
        return new CreateOrderView(this);
    }

    public void getDisplayOrder() {
        navigateTo(new  DisplayOrderController());
    }

    public void getHomeView() {
        navigateTo(new HomeController());
    }
    public void openPaymentView() {
        navigateTo(new PayOrderController(this));
    }

    public boolean isTakeAway() {
        return takeAway;
    }

    public LocalDateTime formatDate() {
        return Global.getTime();
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }


}
