package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.CreateOrderView;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderController extends Controller<CreateOrderView> {

    private final List<OrderItem> orderItems = new ArrayList<>();
    private double reduction = 0.0; // valeur par défaut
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
    public void setReduction(double reduction) {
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
    public Order createOrder(Order.PaymentMethod paymentMethod) throws IllegalStateException {

        // --- 1. VÉRIFICATIONS DE VALIDATION MÉTIER (Lancent des exceptions vers la Vue) ---

        if (selectedClient == null)
            throw new IllegalStateException("Aucun client sélectionné.");

        if (selectedService == null)
            throw new IllegalStateException("Aucun service sélectionné.");

        // Règle : Réduction <= Sous-total
        if (getReduction() > getSubtotal()) {
            throw new IllegalStateException(String.format(
                    "La réduction (%.2f€) ne peut pas être supérieure au sous-total (%.2f€).",
                    getReduction(), getSubtotal()
            ));
        }

        // Règle : Commande à emporter ne peut pas être vide
        if (isTakeAway() && orderItems.isEmpty())
            throw new IllegalStateException("Une commande à emporter doit contenir au moins un article.");

        // Règle : Commande sur place doit avoir > 0 personnes
        if (!isTakeAway() && numberOfPeople <= 0)
            throw new IllegalStateException("Le nombre de personnes effectif doit être supérieur à zéro pour une commande sur place.");

        // Règle : Cohérence Table / TakeAway
        if (isTakeAway()) {
            if (selectedTable != null)
                throw new IllegalStateException("Une commande à emporter ne peut pas être associée à une table.");
        } else {
            if (selectedTable == null)
                throw new IllegalStateException("Une commande sur place doit être associée à une table.");

            // Règle : Capacité de la table
            if (numberOfPeople > selectedTable.getCapacity()) {
                throw new IllegalStateException(
                        "La table choisie ne peut accueillir que " + selectedTable.getCapacity() + " personnes."
                );
            }
        }

// --- DÉBUT DE LA VALIDATION DU SERVICE ---

        var now = Global.getTime();
        var currentTime = now.toLocalTime();
        // Traduction du jour de la semaine (ex: MONDAY -> Lundi)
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
        // Règle : Le restaurant ne peut pas être en période de fermeture
        for (ClosingPeriod period : ClosingPeriod.getAll()) {
            if (!now.toLocalDate().isBefore(period.getStartDate()) && !now.toLocalDate().isAfter(period.getEndDate())) {
                throw new IllegalStateException("Le restaurant est fermé pour : " + period.getReason());
            }
        }

        // Règle : Le service sélectionné doit correspondre au jour actuel
        if (selectedService.getWeekDay() != today) {
            throw new IllegalStateException("Le service sélectionné (" + selectedService.getName() + " - " + selectedService.getWeekDay() +
                    ") n'est pas valide pour aujourd'hui (" + today.name() + ").");
        }

        // Règle : Validation de l'heure du service
        if (!takeAway) {
            // --- COMMANDE SUR PLACE ---
            // Règle : "Les commandes sur place ne peuvent être créées que pendant un service actif."
            boolean isActive = !currentTime.isBefore(selectedService.getStartTime()) &&
                    !currentTime.isAfter(selectedService.getEndTime());

            if (!isActive) {
                throw new IllegalStateException("Le service '" + selectedService.getName() +
                        "' n'est pas actif actuellement. Les commandes sur place sont impossibles.");
            }
        } else {
            // --- COMMANDE À EMPORTER ---
            // Règle : "Les commandes à emporter... pour les services à venir du jour courant."
            // (Implique que le service ne doit pas être terminé)

            if (currentTime.isAfter(selectedService.getEndTime())) {
                throw new IllegalStateException("Le service '" + selectedService.getName() + "' est déjà terminé pour aujourd'hui.");
            }
        }

        // --- FIN DE LA VALIDATION DU SERVICE ---


        // --- 2. PERSISTANCE (Après toutes les validations) ---
        try {
            Order order = new Order();
            order.setOrderDate(now.toLocalDate());
            order.setClientId(selectedClient.getId());
            order.setTableId(selectedTable != null ? selectedTable.getId() : null);
            order.setTakeAway(takeAway);
            order.setOnline(false); // Créé par employé/patron
            order.setServiceId(selectedService.getId());
            order.setEmployeeId(Security.isLogged() ? Security.getLoggedUser().getId() : null);
            order.setReservationId(null);
            order.setEffectivePeopleCount(numberOfPeople);
            order.setDiscount(reduction);
            order.setPaymentMethod(paymentMethod);

            order.save();

            // Enregistrement des articles
            for (OrderItem item : orderItems) {
                item.setOrderId(order.getId());
                item.save();
            }

            return order;

        } catch (Exception e) {
            // Gère les erreurs de la base de données (ex: contrainte unique)
            System.err.println("Erreur lors de la création de la commande : " + e.getMessage());
            e.printStackTrace(); // Affiche la trace complète dans la console
            return null; // Retourne null en cas d'échec de la DB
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



    public boolean isTakeAway() {
        return takeAway;
    }


    public List<OrderItem> getOrderItems() {
        return orderItems;
    }


}
