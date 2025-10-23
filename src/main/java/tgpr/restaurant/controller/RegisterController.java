package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.User;
import tgpr.restaurant.view.RegisterView;

import static tgpr.framework.Tools.hash;

public class RegisterController extends Controller<RegisterView> {
    private final RegisterView view;
    private User user;
    private final boolean isNew;

    public RegisterController() {
        this(null);
    }

    public RegisterController(User user) {
        this.user = user;
        isNew = user == null;
        view = new RegisterView(this, user);
    }

    @Override
    public RegisterView getView() {
        return view;
    }

    public User getUser() {
        return user;
    }
    public void save(String lastName, String firstName, String email, String password, User.Role role) {
        var hashedPassword = password.isBlank() ? password : hash(password);
        user = new User(lastName, firstName, email, hashedPassword, role);
        user.save();
        view.close();
    }
}
