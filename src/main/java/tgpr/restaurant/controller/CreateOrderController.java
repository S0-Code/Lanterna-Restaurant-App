package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.CreateOrderView;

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
        order.save();

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.save();
        }

        return order;
    }

    @Override
    public CreateOrderView getView() {
        return new CreateOrderView(this);
    }
}
