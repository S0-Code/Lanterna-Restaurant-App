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
    public void setReduction(int reduction) {
        // Ajout d'une validation simple pour éviter les réductions négatives
        if (reduction >= 0) {
            this.reduction = reduction;
        } else {
            this.reduction = 0;
        }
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

    // NOUVELLE MÉTHODE : Met à jour la quantité d'un article existant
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

    // NOUVELLE MÉTHODE : Supprime un article par index
    public void removeProduct(int itemIndex) {
        if (itemIndex >= 0 && itemIndex < orderItems.size()) {
            orderItems.remove(itemIndex);
        }
    }

    // NOUVELLE MÉTHODE : Récupère un OrderItem par index
    public OrderItem getOrderItem(int itemIndex) {
        // La condition correcte est d'utiliser orderItems et de vérifier la taille
        if (itemIndex >= 0 && itemIndex < orderItems.size()) {
            return orderItems.get(itemIndex);
        }
        return null;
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

            // Vérifications générales
            if (selectedClient == null)
                throw new IllegalStateException("Aucun client sélectionné.");
            if (isTakeAway() && orderItems.isEmpty())
                throw new IllegalStateException("Une commande à emporter doit contenir au moins un article.");

            var now = Global.getTime();
//            var currentTime = now.toLocalTime();
//            var today = Service.WeekDay.valueOfIgnoreCase(now.getDayOfWeek().toString());
//
//            // Sélection du service
//            if (!takeAway) {
//                // Sur place → service actif obligatoire
//                selectedService = Service.getAll().stream()
//                        .filter(s -> s.getWeekDay() == today)
//                        .filter(s -> !currentTime.isBefore(s.getStartTime()) && !currentTime.isAfter(s.getEndTime()))
//                        .findFirst()
//                        .orElseThrow(() -> new IllegalStateException("Aucun service n'est actuellement en cours. Impossible de commander sur place."));
//            } else {
//                // À emporter → service à venir aujourd’hui
//                selectedService = Service.getAll().stream()
//                        .filter(s -> s.getWeekDay() == today)
//                        .filter(s -> currentTime.isBefore(s.getStartTime()))
//                        .findFirst()
//                        .orElseThrow(() -> new IllegalStateException("Aucun service à venir aujourd'hui pour une commande à emporter."));
//            }

            // Capacité table (sur place uniquement)
            if (!takeAway && selectedTable != null && numberOfPeople > selectedTable.getCapacity()) {
                throw new IllegalStateException(
                        "La table choisie ne peut accueillir que " + selectedTable.getCapacity() + " personnes."
                );
            }

            // Création
            Order order = new Order();
            order.setOrderDate(now.toLocalDate());
            order.setClientId(selectedClient.getId());
            order.setTableId(selectedTable != null ? selectedTable.getId() : null);
            order.setTakeAway(takeAway);
            order.setOnline(false);
            order.setServiceId(selectedService.getId());
            order.setEmployeeId(Security.isLogged() ? Security.getLoggedUser().getId() : null);
            order.setReservationId(null);
            order.setEffectivePeopleCount(numberOfPeople);
            order.setDiscount(reduction);

            //  ICI → paiement peut être NULL
            order.setPaymentMethod(paymentMethod);

            order.save();

            // Enregistrement des articles
            for (OrderItem item : orderItems) {
                item.setOrderId(order.getId());
                item.save();
            }

            return order;

        } catch (Exception e) {
            System.err.println("Erreur lors de la création de la commande : " + e.getMessage());
            return null;
        }
    }




    @Override
    public CreateOrderView getView() {
        return new CreateOrderView(this);
    }

    public void getDisplayOrder() {
        getView().close();
        DisplayOrderController.goToGoodDisplayOrderView();
    }

    public void getHomeView() {
        navigateTo(new HomeController());
    }


    public boolean isTakeAway() {
        return takeAway;
    }


    public List<OrderItem> getOrderItems() {
        return orderItems;
    }


}
