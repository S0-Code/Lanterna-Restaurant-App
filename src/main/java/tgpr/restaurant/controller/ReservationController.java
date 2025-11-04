package tgpr.restaurant.controller;

import tgpr.restaurant.model.*;
import tgpr.restaurant.view.ReservationView;
import tgpr.framework.Controller;

import java.time.LocalDate;
import java.util.List;

public class ReservationController extends Controller<ReservationView> {
    private final ReservationView view = new ReservationView(this);

    @Override
    public ReservationView getView() {
        return view;
    }

    public List<Reservation> getReservation() {
        return Reservation.getAll();
    }

    public static boolean isTableAvailable(int table, String service, LocalDate date) {
        return Reservation.isTableAvailable(table, service, date);
    }

    /**
     * Crée une réservation.
     * numberOfPeople : nombre de personnes
     * clientId : id du client connecté
     * tableId : id réel de la table (pas l'index)
     * time : 1 => midi, sinon => soir
     * date : date choisie
     */
    public void addReservation(int numberOfPeople, int clientId, int tableId, int time, LocalDate date) {
        String dayOfWeek = date.getDayOfWeek().toString(); // ex: MONDAY -> on normalisera en lower quand on cherchera
        String moment = (time == 1) ? "midi" : "soir";

        // récupère l'id du service ou lève une exception si introuvable
        int serviceId = Service.getIdByDate(moment, dayOfWeek);

        // crée et enregistre
        Reservation newReservation = new Reservation(numberOfPeople, clientId, tableId, serviceId, true, date);
        newReservation.save();
    }

    public boolean isTableAvailable (int tableId, int time, LocalDate date){
        String moment = (time == 1) ? "midi" : "soir";
        return Reservation.isTableAvailable(tableId, moment, date);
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
