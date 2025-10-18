package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import tgpr.restaurant.controller.LoginController;

import java.util.List;


public class LoginView extends BasicWindow {
    private final LoginController controller;
    private final TextBox txtEmail;
    private final TextBox txtPassword;
    private final Button btnLogin;

    public LoginView(LoginController controller) {
        this.controller = controller;

        setTitle("Connexion Restaurant");
        setHints(List.of(Hint.CENTERED));

        Panel root = new Panel();
        setComponent(root);

        Panel panel = new Panel().setLayoutManager(new GridLayout(2).setTopMarginSize(1).setVerticalSpacing(1))
                .setLayoutData(Layouts.LINEAR_CENTER).addTo(root);
        panel.addComponent(new Label("Email : "));
        txtEmail = new TextBox().addTo(panel);
        panel.addComponent(new Label("Mot de passe : "));
        txtPassword = new TextBox().setMask('*').addTo(panel);

        new EmptySpace().addTo(root);

        Panel buttons = new Panel().setLayoutManager(new LinearLayout(Direction.HORIZONTAL))
                .setLayoutData(Layouts.LINEAR_CENTER).addTo(root);
        btnLogin = new Button("Connexion", this::login).addTo(buttons);

        new EmptySpace().addTo(root);
        Button btnback = new Button("Retour", this::back).addTo(buttons);

        new EmptySpace().addTo(root);
        Button btnExit = new Button("Quitter", this::exit).addTo(buttons);

//
//        Button btnSeedData = new Button("Reset Database", this::seedData);
//        Panel debug = Panel.verticalPanel(LinearLayout.Alignment.Center,
//                new Button("Login as default admin", this::logAsDefaultAdmin),
//                new Button("Login as default member", this::logAsDefaultMember),
//                btnSeedData
//        );
//        debug.withBorder(Borders.singleLine(" For debug purpose ")).addTo(root);

        txtEmail.takeFocus();
    }

//    private void seedData() {
//        controller.seedData();
//        btnLogin.takeFocus();
//    }
//

    private void login() {
        var errors = controller.login(txtEmail.getText(), txtPassword.getText());
        if (!errors.isEmpty()) {
            txtEmail.takeFocus();
        }
    }

    private void back() {
        controller.back();
    }

    private void exit() {
        controller.exit();
    }
//    private void logAsDefaultAdmin() {
//        controller.login(Configuration.get("default.admin.pseudo"), Configuration.get("default.admin.password"));
//    }
//
//    private void logAsDefaultEmployee() {
//        controller.login(Configuration.get("default.member.pseudo"), Configuration.get("default.member.password"));
//    }
}
