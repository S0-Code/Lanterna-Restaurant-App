package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.*;
import tgpr.restaurant.view.ReservationView;

import java.time.LocalDate;
import java.util.List;

public class ReservationController extends Controller<ReservationView> {

    private final ReservationView view = new ReservationView(this);

    @Override
    public ReservationView getView() {
        return view;
    }

    public User getLoggedUser() {
        return Security.getLoggedUser();
    }

    public LocalDate nowDate() {
        return Global.getTime().toLocalDate();
    }

    public List<Table> getTablesByCapacity(int nb) {
        return Table.getByCapacity(nb);
    }

    public Table findFirstAvailableTable(int nbPersonnes, int serviceIndex, LocalDate date) {
        List<Table> tables = getTablesByCapacity(nbPersonnes);
        if (tables == null || tables.isEmpty()) return null;
        for (Table t : tables) {
            if (Reservation.isTableAvailable(t.getId(), serviceIndex == 1 ? "soir" : "midi", date)) {
                return t;
            }
        }
        return null;
    }

    public boolean isTableAvailable(int tableId, int timeIndex, LocalDate date) {
        return Reservation.isTableAvailable(tableId, timeIndex == 1 ? "soir" : "midi", date);
    }

    public boolean doesServiceExist(int timeIndex, LocalDate date) {
        String moment = timeIndex == 1 ? "soir" : "midi";
        int serviceId = Service.getIdByDate(moment, date.getDayOfWeek().toString());
        return serviceId != 0;
    }

    public List<User> getClients() {
        return User.getAll().stream().filter(u -> u.getRole() == User.Role.Client).toList();
    }

    public String formatClient(User c) {
        return c.getLastName() + ", " + c.getFirstName();
    }

    public void addReservation(Reservation r, int numberOfPeople, int clientId, int tableId, int time, Integer employeeId, LocalDate date) {
        String dayOfWeek = date.getDayOfWeek().toString();
        String moment = (time == 1) ? "soir" : "midi";
        int serviceId = Service.getIdByDate(moment, dayOfWeek);
        boolean online = (employeeId == null);
        if (r == null) {
            r = new Reservation(numberOfPeople, clientId, tableId, serviceId, employeeId, online, date);
        } else {
            r.setNumberOfPeople(numberOfPeople);
            r.setClientId(clientId);
            r.setTableId(tableId);
            r.setServiceId(serviceId);
            r.setEmployeeId(employeeId);
            r.setOnline(online);
            r.setReservationDate(date);
        }
        Reservation.setPendingReservation(r);
    }

    public static void saveReservation() {
        Reservation.getPendingReservation().save();
        Reservation.setPendingReservationNull();
        DisplayOrderController.goToGoodDisplayOrderView();
    }

    public void deleteReservation() {
        if (askConfirmation("Etes-vous sûr de vouloir supprimer votre réservation ?", "Supprimer votre réservation")) {
            Reservation.getPendingReservation().delete();
        }
        Reservation.setPendingReservationNull();
        DisplayOrderController.goToGoodDisplayOrderView();
    }


    // --- navigation shortcuts ---
    public void login() {
        view.close();
        navigateToLogin();
    }

    public void logout() {
        Security.logout();
        view.close();
        navigateToHome();
    }

    public void exit() {
        Reservation.setPendingReservationNull();
        view.close();
    }

    public void navigateToLogin() {
        navigateTo(new LoginController());
    }

    public void navigateToHome() {
        navigateTo(new HomeController());
    }

    public static void goToNewReservationView() {
        ReservationView.openFromEditFalse();
        navigateTo(new ReservationController());
    }

    public static void goToEditReservationView() {
        ReservationView.openFromEditTrue();
        navigateTo(new ReservationController());
    }
}
