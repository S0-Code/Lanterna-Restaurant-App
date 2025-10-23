package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.framework.Controller;
import tgpr.restaurant.controller.ReservationController;
import tgpr.restaurant.controller.TestController;
import tgpr.restaurant.model.User;

import java.util.List;

public class TestView extends DialogWindow {

    private final TestController controller;

    private ObjectTable<User> tblUsers;

    public TestView(TestController controller) {
        super("Test");

        this.controller = controller;

        setHints(List.of(Hint.EXPANDED));

        var root = createPanel();
        setComponent(root);

        refresh();
    }

//    private Panel createPanel() {
//        var panel = Panel.gridPanel(1);
//
//        tblUsers = new ObjectTable<>(
//                new ColumnSpec<>("Nom", User::getLastName),
//                new ColumnSpec<>("Prénom", User::getFirstName),
//                new ColumnSpec<>("Email", User::getEmail),
//                new ColumnSpec<>("Rôle", User::getRole)
//        ).centerCenter()
//                .grow(true, true)
//                .addTo(panel);
//
//        tblUsers.setSelectAction(this::displayUser);
//
//        return panel;
//    }

    private Panel createPanel() {
        var panel = Panel.gridPanel(1);



        Label lblWelcome = new Label("Vous êtes bien connecté !!!")
                .centerCenter()
                .addTo(panel);

        // Tableau des utilisateurs
        tblUsers = new ObjectTable<>(
                new ColumnSpec<>("Nom", User::getLastName),
                new ColumnSpec<>("Prénom", User::getFirstName),
                new ColumnSpec<>("Email", User::getEmail),
                new ColumnSpec<>("Rôle", User::getRole)
        ).centerCenter()
                .grow(true, true)
                .addTo(panel);

        tblUsers.setSelectAction(this::displayUser);

        // --- Bouton pour naviguer vers ReservationView ---
        panel.addComponent(new EmptySpace());
        var btnReservation = new Button("Réserver une table", this::openReservationView);
        btnReservation.setLayoutData(GridLayout.createLayoutData(
                GridLayout.Alignment.CENTER,
                GridLayout.Alignment.CENTER,
                false,
                false
        ));
        panel.addComponent(btnReservation);

        return panel;
    }


    private void displayUser() {
        controller.displayUser(tblUsers.getSelected());
    }

    private void refresh() {
        var users = controller.getUsers();
        tblUsers.setItems(users);
    }

    private void openReservationView() {
        Controller.navigateTo(new ReservationController());
    }
}
