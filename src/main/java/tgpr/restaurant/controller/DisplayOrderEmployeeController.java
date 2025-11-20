package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.DisplayOrderEmployeeView;
import tgpr.restaurant.view.ReservationView;
import tgpr.restaurant.controller.DisplayMenuController;
import tgpr.restaurant.controller.DisplayCartController;
import tgpr.restaurant.controller.EditOrderController; // N'oublie pas l'import

import java.util.Collections;
import java.util.List;

public class DisplayOrderEmployeeController extends Controller<DisplayOrderEmployeeView> {
    private final DisplayOrderEmployeeView view;

    public DisplayOrderEmployeeController() {
        this.view = new DisplayOrderEmployeeView(this);
    }

    @Override
    public DisplayOrderEmployeeView getView() {
        return view;
    }

    // -------- NAVIGATION --------
    /*
     * Permet d’éditer une réservation en la définissant comme pendante
     */
    public void editReservation(Reservation r) {
        Reservation.setPendingReservation(r);  // stocke la réserve dans un singleton temporaire
        ReservationController.goToEditReservationView(); // ouvre la vue réservation chargée avec la réservation pendante
    }

    public void navigateToPayOrder(int orderId) {
        navigateTo(new PayOrderController(orderId));
    }

    public void deleteOrder(int id) {
        if (askConfirmation("Etes-vous sûr de vouloir supprimer cette commande ?", "Confirmation de suppression")){
            Order order = Order.getByKey(id);
            order.delete();
        }

    }




    /** Ouvre la vue de réservation de table */
    public void getReservationView() {
        ReservationController.goToNewReservationView();
    }


    /** Ouvre la vue du menu */
    public void getMenuView() {
        navigateTo(new DisplayMenuController());
    }

    /** Ouvre la vue du panier */
    public void getCreateOrderView() {
        // Vérification ouverture restaurant
//        boolean isOpen = Global.isRestaurantOpenNow();
//        String heureDebug = Global.getFormattedTime();
//        if (!isOpen) {
//            showError(
//                    "Le restaurant est fermé à la date/heure actuelle : " + heureDebug +
//                            "\n",
//                    "Restaurant fermé"
//            );
//            return;
//        }

        // Navigation OK
        navigateTo(new CreateOrderController());
    }

    /** Ouvre la gestion des tables (ou panier si la vue table n'est pas encore faite) */
    public void getTableView() {
        navigateTo(new DisplayCartController());
    }

    /** Ouvre la vue de gestion du panier */
    public void getPanierView() {
        navigateTo(new DisplayCartController());
    }

    /** Retour accueil */
    public void backToHome() {
        navigateTo(new HomeController());
    }

    // Navigation vers la vue d'inscription
    public void getRegisterView() {
        navigateTo(new RegisterController());
    }

    // Navigation vers la vue des disponibilités des tables
    public void getTableAvailability() {
        navigateTo(new DisplayTablesAvailabilityController());
    }

    /** Déconnexion et retour accueil */
    public void logout() {
        Security.logout();
        navigateTo(new HomeController());
    }

    /** Quitte la vue courante pour le home */
    public void exit() {
        navigateTo(new HomeController());
    }

    /** Navigation vers l'édition d'une commande via son id */
    public void navigateToEditOrder(int orderId) {
        navigateTo(new EditOrderController(orderId));
    }

    // -------- RECHERCHE DES DONNÉES --------

    /**
     * Cherche les réservations pour un client (nom/prénom contient clientName)
     * @param clientName motif ou fragment à chercher ("" = tous)
     * @param showAll true pour TOUT (passé, futur), false pour seulement les à venir
     */
    public List<Reservation> getReservationsForClient(String clientName, boolean showAll) {
        return Reservation.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }

    /**
     * Cherche les commandes pour un client (nom/prénom contient clientName)
     * @param clientName motif à chercher ("" = tous)
     * @param showAll true pour tout (payées comprises), false seulement en "cours"
     */
    public List<Order> getOrdersForClient(String clientName, boolean showAll) {
        return Order.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }

    /** (Optionnel : méthodes pour "tout afficher" si besoin, à adapter si ta vue utilise ce pattern) */
    // public List<Reservation> getAllUpcomingReservations(boolean showAll) {
    //     return Reservation.getAllUpcoming(showAll);
    // }
    // public List<Order> getAllUnpaidOrders(boolean showAll) {
    //     return Order.getAllUnpaid(showAll);
    // }
}
