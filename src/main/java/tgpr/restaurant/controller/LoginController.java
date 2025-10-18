package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.framework.Error;
import tgpr.framework.ErrorList;
import tgpr.framework.Model;
import tgpr.restaurant.RestaurantApp;
import tgpr.restaurant.model.User;
//import tgpr.restaurant.model.UserValidator;
//import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.LoginView;

import java.util.List;

public class LoginController extends Controller<LoginView> {
//    public void exit() {
//        System.exit(0);
//    }

//    public List<Error> login(String pseudo, String password) {
//        var errors = new ErrorList();
//        errors.add(MemberValidator.isValidPseudo(pseudo));
//        errors.add(MemberValidator.isValidPassword(password));
//
//        if (errors.isEmpty()) {
//            var member = Member.checkCredentials(pseudo, password);
//            if (member != null) {
//                Security.login(member);
//                navigateTo(new MemberListController());
//            } else
//                showError(new Error("invalid credentials"));
//        } else
//            showErrors(errors);
//
//        return errors;
//    }

//    public void seedData() {
//        Model.seedData(TutoApp.DATABASE_SCRIPT_FILE);
//    }

    @Override
    public LoginView getView() {
        return new LoginView(this);
    }
}
