package tgpr.restaurant.model;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Security {


    private static User loggedUser = null;
    private static LocalDateTime simulatedTime = null; // heure simulée si définie


    // --- Gestion utilisateur ---
    public static User getLoggedUser() {
        return loggedUser;
    }

    public static void login(User user) {

        Cart guestCart = User.guest().getCart();
        Cart userCart = user.getCart();

        System.out.println("guestCart == userCart ? " + (guestCart == userCart));
        System.out.println("guestCart items (avant): " + guestCart.getCartItems().size());
        System.out.println("userCart items (avant): " + userCart.getCartItems().size());

        // copier les items sans modifier la liste qu'on parcourt
        userCart.getCartItems().addAll(new ArrayList<>(guestCart.getCartItems()));

        // vider le panier invité
        guestCart.clear();

        // connecter l'utilisateur
        loggedUser = user;

        if (Reservation.getPendingReservation() != null && loggedUser.getRole() == User.Role.Client){
            Reservation.getPendingReservation().setClientId(loggedUser.getId());
            Reservation.getPendingReservation().save();
        } else {
            Reservation.setPendingReservationNull();
        }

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

    // --- Vérification des rôles ---
    public static boolean hasRole(User.Role... roles) {
        if (loggedUser == null) return false;
        for (User.Role role : roles) {
            if (loggedUser.getRole() == role)
                return true;
        }
        return false;
    }


}
