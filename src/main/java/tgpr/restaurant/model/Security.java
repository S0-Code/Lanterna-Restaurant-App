package tgpr.restaurant.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Security {
    private static User loggedUser = null;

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
        login(null);
    }

    public static LocalDateTime setTime(){
        return java.time.LocalDateTime.now();
    }
    public static String getTime(){
        return setTime().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm"));
    }
}
