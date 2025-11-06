package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.Reservation;
import tgpr.restaurant.model.User;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.DisplayOrderEmployeeView;
import tgpr.restaurant.view.ReservationView;
import tgpr.restaurant.controller.DisplayMenuController;
import tgpr.restaurant.controller.DisplayCartController;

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

    // Navigation vers la vue de réservation de table
    public void getReservationView() {
        navigateTo(new ReservationController());
    }

    // Navigation vers la vue du menu
    public void getMenuView() {
        navigateTo(new DisplayMenuController());
    }

    // Navigation vers la vue du panier
    public void getCreateOrderView() {
        navigateTo(new CreateOrderController());
    }

    // Navigation vers la vue des tables
    public void getTableView() {
        navigateTo(new DisplayCartController());
    }

    // Navigation vers la vue du panier
    public void getPanierView() {
        navigateTo(new DisplayCartController());
    }

    // Retour accueil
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

    /**
     * Cherche les réservations pour un client (nom ou prénom contenant clientName).
     * showAll = afficher tout (passé et présent)
     */
    public List<Reservation> getReservationsForClient(String clientName, boolean showAll) {
        // À remplacer par une méthode statique qui interroge par LIKE/contains sur nom OU prénom
        return Reservation.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }

    /**
     * Cherche les commandes pour un client (nom ou prénom contenant clientName).
     * showAll = afficher commandes payées et non payées
     */
    public List<Order> getOrdersForClient(String clientName, boolean showAll) {
        // À remplacer par une méthode statique qui interroge par LIKE/contains sur nom OU prénom
        return Order.findByClientNameLike(clientName == null ? "" : clientName, showAll);
    }
}
