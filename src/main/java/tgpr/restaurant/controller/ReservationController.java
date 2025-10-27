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



}
