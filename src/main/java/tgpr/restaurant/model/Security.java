package tgpr.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;

public class Security {
    private static User loggedUser;
    private static LocalDateTime simulatedTime = null; // heure simulée si définie

    // --- Gestion utilisateur ---
    public static User getLoggedUser() {
        return loggedUser;
    }

    public static void login(User user) {
        user.getCart().addAll(User.guest().getCart());
        User.guest().getCart().clear();
        loggedUser = user;
    }

    public static boolean isLogged() {
        return loggedUser != null;
    }

    public static User getLoggedUserOrGuest() {
        return isLogged() ? loggedUser : User.guest();
    }

    public static List<OrderItem> currentCart() {
        return getLoggedUserOrGuest().getCart();
    }

    public static boolean isLoggedUser(User user) {
        return loggedUser != null && loggedUser.equals(user);
    }

    public static void logout() {
        loggedUser = null;
    }

    // --- Gestion du temps ---
    public static LocalDateTime getTime() {
        // Si une heure simulée est définie, on la renvoie, sinon on renvoie la vraie heure actuelle
        return (simulatedTime != null) ? simulatedTime : LocalDateTime.now();
    }

    public static void setTime(LocalDateTime time) {
        simulatedTime = time; // l'utilisateur définit une date/heure simulée
    }

    public static void resetTime() {
        simulatedTime = null; // revient à la vraie heure
    }

    public static boolean isTimeSimulated() {
        return simulatedTime != null;
    }
}
