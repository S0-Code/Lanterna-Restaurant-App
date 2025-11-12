package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.framework.Error;
import tgpr.framework.ErrorList;
import tgpr.framework.Model;
import tgpr.restaurant.RestaurantApp;
import tgpr.restaurant.model.Reservation;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.User;
import tgpr.restaurant.model.UserValidator;
import tgpr.restaurant.view.LoginView;

import java.util.List;

public class LoginController extends Controller<LoginView> {

    public List<Error> login(String email, String password) {
        var errors = new ErrorList();

        // Vérification des champs
        errors.add(UserValidator.isValidEmail(email));
        if (password == null || password.isBlank())
            errors.add(new Error("Mot de passe requis", User.Fields.Password));

        if (errors.isEmpty()) {
            var user = User.checkCredentials(email, password);
            if (user != null) {
                Security.login(user);
                navigateTo(new HomeController());
            } else {
                showError(new Error("Email ou Mot de passe incorrect"));
            }
        } else {
            showErrors(errors);
        }

        return errors;
    }

        public void seedData() {
        Model.seedData(RestaurantApp.DATABASE_SCRIPT_FILE);
    }

    @Override
    public LoginView getView() {
        return new LoginView(this);
    }

    public void exit() {
        System.exit(0);
    }

    public void back() {
        Reservation.setPendingReservationNull();
        navigateTo(new HomeController());
    }
}
