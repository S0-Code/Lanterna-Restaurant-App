package tgpr.restaurant.model;

import java.time.LocalDateTime;

public class Global {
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
}
