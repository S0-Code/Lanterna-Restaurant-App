package tgpr.restaurant.model;

import tgpr.framework.Model;
import tgpr.restaurant.RestaurantApp;

import java.time.LocalDateTime;

public class Global {

    // Réinitialiser la base de données
    public static void seedData() {
        Model.seedData(RestaurantApp.DATABASE_SCRIPT_FILE);
        System.out.println("La Base de donée a été mise à jour !");
    }

    // --- Gestion du temps ---
    private static LocalDateTime simulatedTime = null; // heure simulée si définie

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
    public static String getFormattedTime() {
        var formatter = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm");
        return getTime().format(formatter) + (isTimeSimulated() ? " (Simulée)" : " (Réelle)");
    }

    //--- Gestion des services---

    public static String getCurrentServiceStatusText() {
        var now = getTime();
        var time = now.toLocalTime();
        var today = Service.WeekDay.valueOfIgnoreCase(now.getDayOfWeek().name());

        var active = Service.getAll().stream().filter(s ->
                s.getWeekDay() == today &&
                        !time.isBefore(s.getStartTime()) &&
                        !time.isAfter(s.getEndTime())
        ).findFirst();

        if (active.isPresent()) {
            return "Ouvert (service : " + active.get().getName() + ")";
        }

        return "Fermé (" + getFormattedTime() + ")";
    }
    public static boolean isRestaurantOpenNow() {
        return Service.getServiceIdFunctionGlobalTime() != -1;
    }



}
