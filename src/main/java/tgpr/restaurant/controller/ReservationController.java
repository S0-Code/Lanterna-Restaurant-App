package tgpr.restaurant.controller;

import tgpr.restaurant.model.*;
import tgpr.restaurant.view.ReservationView;
import tgpr.framework.Controller;

import java.time.LocalDate;
import java.util.List;

import static tgpr.restaurant.model.Reservation.getPendingReservation;
import static tgpr.restaurant.model.Reservation.setPendingReservation;

public class ReservationController extends Controller<ReservationView> {
    private final ReservationView view = new ReservationView(this);

    @Override
    public ReservationView getView() {
        return view;
    }

    public List<Reservation> getReservation() {
        return Reservation.getAll();
    }

    /**
     * Crée une réservation.
     * numberOfPeople : nombre de personnes
     * clientId : id du client connecté
     * tableId : id réel de la table (pas l'index)
     * time : 1 => midi, sinon => soir
     * date : date choisie
     */

    public void addReservation(int numberOfPeople, int clientId, int tableId, int time, Integer employeeId, LocalDate date) {
        String dayOfWeek = date.getDayOfWeek().toString(); // ex: MONDAY -> on normalisera en lower quand on cherchera
        String moment = (time == 1) ? "soir" : "midi";
        // récupère l'id du service ou lève une exception si introuvable
        int serviceId = Service.getIdByDate(moment, dayOfWeek);
        boolean online = (employeeId == null);
        // crée et enregistre
        Reservation newReservation = new Reservation(numberOfPeople, clientId, tableId, serviceId, employeeId, online, date);
        setPendingReservation(newReservation);
    }

    public void saveReservation(){
        getPendingReservation().save();
        System.out.println("Reservation enregistrée");
        navigateTo(new HomeController());
    }

    public static boolean serviceExist(int time, LocalDate date){
        String dayOfWeek = date.getDayOfWeek().toString();
        String moment = (time == 1) ? "soir" : "midi";
        int serviceId = Service.getIdByDate(moment, dayOfWeek);
        return (serviceId != 0);
    }

    public static boolean isTableAvailable (int tableId, int time, LocalDate date){
        String moment = (time == 1) ? "soir" : "midi";
        return Reservation.isTableAvailable(tableId, moment, date);
    }

    public List<User> getClients() {
        return User.getAll().stream()
                .filter(u -> u.getRole() == User.Role.Client)
                .toList();
    }

    public String formatClient(User c) {
        return c.getLastName() + ", " + c.getFirstName();
    }

    public void logout(){
        Security.logout();
        getView().close();
        navigateTo(new HomeController());
    }

    public void login(){
        getView().close();
        navigateTo(new LoginController());
    }

    public void exit(){
        getView().close();
        navigateTo(new HomeController());
    }
}
