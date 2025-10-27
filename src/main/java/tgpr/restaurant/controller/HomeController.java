package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.framework.Model;
import tgpr.restaurant.RestaurantApp;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.User;
import tgpr.restaurant.view.HomeView;
//import tgpr.restaurant.view.LoginView;
//import tgpr.restaurant.view.RegisterView;
//import tgpr.restaurant.view.MenuView;
//import tgpr.restaurant.view.CartView;
//import tgpr.restaurant.view.TableBookingView;

public class HomeController extends Controller<HomeView> {

    // Pour tester, on suppose qu'on a l'utilisateur actuel
    private User currentUser = null; // null si pas connecté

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

    // Navigation vers la vue des commandes
//    public void getDisplayOrderView() {
//        navigateTo(new DisplayOrderController());
//    }

    // Navigation vers la vue du menu
    public void getDisplayMenuView() {
        navigateTo(new DisplayMenuController());
    }

    // Navigation vers la vue du panier
    public void getMyCartView() {
//        navigateTo(new CartController());
    }

    // Réinitialiser la base de données
    public void seedData() {
        Model.seedData(RestaurantApp.DATABASE_SCRIPT_FILE);
        System.out.println("La Base de donée a été mise à jour !");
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
