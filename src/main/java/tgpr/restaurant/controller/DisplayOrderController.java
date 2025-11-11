package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.Reservation;
import tgpr.restaurant.model.User;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.DisplayOrderView;
import tgpr.restaurant.view.ReservationView;

import java.util.Collections;
import java.util.List;

public class DisplayOrderController extends Controller<DisplayOrderView> {
    private final DisplayOrderView view;

    public DisplayOrderController() {
        this.view = new DisplayOrderView(this);
    }

    @Override
    public DisplayOrderView getView() {
        return view;
    }


    /*
     * Permet d’éditer une réservation en la définissant comme pendante
     */
    public void editReservation(Reservation r) {
        Reservation.setPendingReservation(r);  // stocke la réserve dans un singleton temporaire
        ReservationController.goToEditReservationView(); // ouvre la vue réservation chargée avec la réservation pendante

    }

    // Navigation vers la vue de réservation de table
    public void getReservationView() {
       ReservationController.goToNewReservationView();
    }

    // Navigation vers la vue du menu
    public void getMenuView() {
        navigateTo(new DisplayMenuController());
    }

    // Navigation vers la vue du panier
    public void getPanierView() {
        navigateTo(new DisplayCartController());
    }

    // Navigation vers la vue des tables
    public void getTableView() {
        navigateTo(new DisplayTablesAvailabilityController());  //pour le moment navigue vers panier car pas de vue table
    }

//    // Navigation vers la vue des modifs commandes
//    public void navigateToEditOrder(int reservationId) {
//        navigateTo(new EditOrderController(reservationId));
//    }

    public User.Role getCurrentUserRole() {
        User user = Security.getLoggedUser();
        if (user == null) return null;
        return user.getRole();
    }


    /**
     * Retourne les commandes du client connecté, ou liste vide si pas de user.
     */
    public List<Order> getClientOrders() {
        User user = Security.getLoggedUser();
        if (user == null) return Collections.emptyList();
        return user.getClientOrders();
    }

    public static void goToGoodDisplayOrderView(){
        User.Role role = Security.getLoggedUser().getRole();

       if (role == User.Role.Client){
           navigateTo(new DisplayOrderController());
       } else if (role== User.Role.Boss) {
           navigateTo(new DisplayOrderBossController());
       } else navigateTo(new DisplayOrderEmployeeController());
    }



    // Optionnel : navigation de retour
    public void backToHome() {
        navigateTo(new HomeController());
    }

    public void logout(){
        Security.logout();
        navigateTo(new  HomeController());
    }

    public void exit(){
        navigateTo(new  HomeController());
    }



    public List<Reservation> getClientReservations() {
        User currentUser = Security.getLoggedUser();
        if (currentUser == null) return Collections.emptyList();

        // On utilise la méthode déjà définie dans User
        return currentUser.getClientReservations();
    }

}