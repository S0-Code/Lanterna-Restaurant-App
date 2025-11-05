package tgpr.restaurant.controller;

import tgpr.framework.Controller;

import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.User;
import tgpr.restaurant.view.HomeView;

public class HomeController extends Controller<HomeView> {

    @Override
    public HomeView getView() {
        return new HomeView(this);
    }

    // Navigation vers la vue de connexion
    public void getLoginView() {
        navigateTo(new LoginController());
    }

    // Navigation vers la vue d'inscription
    public void getRegisterView() {
        navigateTo(new RegisterController());
    }

    // Navigation vers la vue de réservation de table
    public void getReservationView() {
        navigateTo(new ReservationController());
    }

    // Navigation vers la vue de Faire une commande
    public void getCreateOrderView() {
        var currentUser = Security.getLoggedUser();

        // 1) Pas connecté → message + redirection Login
        if (currentUser == null) {
            showInfo("Connexion requise");
            navigateTo(new LoginController());
            return;
        }

        // 2) Rôle autorisé → ouvrir la création de commande
        if (currentUser.getRole() == User.Role.Employee || currentUser.getRole() == User.Role.Boss) {
            navigateTo(new CreateOrderController());
            return;
        }

        // 3) Rôle non autorisé → message d’accès refusé (pas de GUI direct)
        showError("Vous n’avez pas les droits pour créer une commande.");
    }

    // Navigation vers la vue des commandes (adaptée au rôle)
    public void getDisplayOrderView() {
        if (!Security.isLogged()) {
            showInfo("Connexion requise");
            navigateTo(new LoginController());
            return;
        }

        var currentUser = Security.getLoggedUser();
        switch (currentUser.getRole()) {
            case Boss:
                navigateTo(new DisplayOrderBossController());
                break;
            case Employee:
                navigateTo(new DisplayOrderEmployeeController());
                break;
            case Client:
            default:
                navigateTo(new DisplayOrderController());
                break;
        }
    }

    // Navigation vers la vue du menu
    public void getDisplayMenuView() {
        navigateTo(new DisplayMenuController());
    }

    // Navigation vers la vue du panier
    public void getMyCartView() {
        navigateTo(new DisplayCartController());
    }

    public void logout(){
        Security.logout();
        navigateTo(new  HomeController());
    }

    // Quitter l’application
    public void exit() {
        System.exit(0);
    }

}