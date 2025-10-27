package tgpr.restaurant.model;


public class Security {
    private static User loggedUser = null;

    // --- Gestion utilisateur ---
    public static User getLoggedUser() {
        return loggedUser;
    }

    public static void login(User user) {
        loggedUser = user;
    }

    public static boolean isLogged() {
        return loggedUser != null;
    }

    public static boolean isLoggedUser(User user) {
        return loggedUser != null && loggedUser.equals(user);
    }

    public static void logout() {
        loggedUser = null;
    }

}
