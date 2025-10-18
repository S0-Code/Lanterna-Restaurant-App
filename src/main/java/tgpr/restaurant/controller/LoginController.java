package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.framework.Error;
import tgpr.framework.ErrorList;
import tgpr.framework.Model;
import tgpr.restaurant.RestaurantApp;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.User;
//import tgpr.restaurant.model.UserValidator;
//import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.UserValidator;
import tgpr.restaurant.view.HomeView;
import tgpr.restaurant.view.LoginView;

import java.util.List;

public class LoginController extends Controller<LoginView> {
//    public void exit() {
//        System.exit(0);
//    }

    public List<Error> login(String email, String password) {
        var errors = new ErrorList();
        errors.add(UserValidator.isValidEmail(email));
//        errors.add(UserValidator.isValidPassword(password);
        if (errors.isEmpty()) {
            var user = User.checkCredentials(email, password);
            if (user != null) {
                Security.login(user);
                navigateTo(new TestController());
            } else
                showError(new Error("incorrect informations"));
        } else
            showErrors(errors);

        return errors;
    }

//    public void seedData() {
//        Model.seedData(TutoApp.DATABASE_SCRIPT_FILE);
//    }

    @Override
    public LoginView getView() {
        return new LoginView(this);
    }

    public void exit() {
        System.exit(0);
    }

    public void back() {
    }
}
