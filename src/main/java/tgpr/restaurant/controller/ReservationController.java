package tgpr.restaurant.controller;

import tgpr.restaurant.model.*;
import tgpr.restaurant.view.ReservationView;
import tgpr.framework.Controller;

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



}
