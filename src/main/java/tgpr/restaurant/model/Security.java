package tgpr.restaurant.model;


import java.time.LocalDateTime;
import java.util.List;

public class Security {


    private static User loggedUser = null;
    private static LocalDateTime simulatedTime = null; // heure simulée si définie


    // --- Gestion utilisateur ---
    public static User getLoggedUser() {
        return loggedUser;
    }

    public static void login(User user) {
        user.getCart().getCartItems().addAll(User.guest().getCart().getCartItems());
        User.guest().getCart().clear();
        loggedUser = user;
    }

    public static boolean isLogged() {
        return loggedUser != null;
    }

    public static User getLoggedUserOrGuest() {
        return isLogged() ? loggedUser : User.guest();
    }

    public static Cart currentCart() {
        return getLoggedUserOrGuest().getCart();
    }

    public static boolean isLoggedUser(User user) {
        return loggedUser != null && loggedUser.equals(user);
    }

    public static void logout() {
        loggedUser = null;
    }

}
