package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.DisplayOrderBossView;
import tgpr.restaurant.controller.DisplayMenuController;
import tgpr.restaurant.controller.DisplayCartController;
import tgpr.restaurant.controller.EditOrderController;
import java.util.List;

/**
 * Contrôleur pour les boss - permet SUPPRESSION des réservations passées.
 */
public class DisplayOrderBossController extends Controller<DisplayOrderBossView> {
    private final DisplayOrderBossView view;

    public DisplayOrderBossController() {
        this.view = new DisplayOrderBossView(this);
    }

    @Override
    public DisplayOrderBossView getView() {
        return view;
    }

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


    // Navigation
    public void getReservationView() { ReservationController.goToNewReservationView(); }
    public void getMenuView() { navigateTo(new DisplayMenuController()); }
    public void getCreateOrderView() {

//        // Vérification ouverture restaurant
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

    public void getTableView() { navigateTo(new DisplayCartController()); }
    public void getPanierView() { navigateTo(new DisplayCartController()); }
    public void backToHome() { navigateTo(new HomeController()); }
    public void getRegisterView() { navigateTo(new RegisterController()); }
    public void getTableAvailability() { navigateTo(new DisplayTablesAvailabilityController()); }
    public void logout() { Security.logout(); navigateTo(new HomeController()); }
    public void exit() { navigateTo(new HomeController()); }

    /** Aller à la modification commande */
    public void navigateToEditOrder(int orderId) {
        navigateTo(new EditOrderController(orderId));
    }

    // ---------- RECHERCHE ----------

    public List<Reservation> getReservationsForClient(String clientName, boolean showAll) {
        return Reservation.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }

    public List<Order> getOrdersForClient(String clientName, boolean showAll) {
        return Order.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }

    // ===============================

    /** Permet au boss de supprimer une réservation, passée ou non. */
    public void deleteReservation(int reservationId) {
        Reservation res = Reservation.getByKey(reservationId);
        if(res != null) res.delete();
    }
}
