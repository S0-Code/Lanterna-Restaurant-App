package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import tgpr.framework.Configuration;
import tgpr.restaurant.controller.LoginController;

import java.util.List;

/**
 * Fenêtre de connexion principale de l'application Restaurant.
 * Permet la connexion d'un utilisateur via son email/mot de passe
 * et propose des boutons de connexion rapide à des comptes par défaut
 * (pour le débogage).
 */
public class LoginView extends BasicWindow {

    private final LoginController controller;
    private final TextBox txtEmail;
    private final TextBox txtPassword;
    private final Button btnLogin;

    public LoginView(LoginController controller) {
        this.controller = controller;

        setTitle("Connexion Restaurant");
        setHints(List.of(Hint.CENTERED));

        // --- Conteneur racine ---
        Panel root = new Panel();
        setComponent(root);

        // --- Formulaire de connexion ---
        Panel formlog = new Panel()
                .setLayoutManager(new GridLayout(2)
                        .setTopMarginSize(1)
                        .setVerticalSpacing(1))
                .setLayoutData(Layouts.LINEAR_CENTER)
                .addTo(root);

        formlog.addComponent(new Label("Email : "));
        txtEmail = new TextBox().addTo(formlog);

        formlog.addComponent(new Label("Mot de passe : "));
        txtPassword = new TextBox().setMask('*').addTo(formlog);

        new EmptySpace().addTo(root);

        // --- Boutons principaux ---
        Panel buttons = new Panel()
                .setLayoutManager(new LinearLayout(Direction.HORIZONTAL))
                .setLayoutData(Layouts.LINEAR_CENTER)
                .addTo(root);

        btnLogin = new Button("Connexion", this::login).addTo(buttons);
        new EmptySpace().addTo(root);

        new Button("Retour", this::back).addTo(buttons);
        new EmptySpace().addTo(root);

        new Button("Quitter", this::exit).addTo(buttons);
        new EmptySpace().addTo(root);

        // --- Section de débogage (affichage identique à ton image) ---
        Button btnSeedData = new Button("Reset Database", this::seedData);
        Panel debug = Panel.verticalPanel(LinearLayout.Alignment.Center,
                new Button("Connexion admin par défaut", this::logAsDefaultAdmin),
                new Button("Connexion employé par défaut", this::logAsDefaultEmployee),
                new Button("Connexion client par défaut", this::logAsDefaultClient),
                btnSeedData
        );
        debug.withBorder(Borders.singleLine(" À des fins de débogage ")).addTo(root);

        txtEmail.takeFocus();
    }

    // --- Méthodes principales ---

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

    private void seedData() {
        controller.seedData();
        btnLogin.takeFocus();
    }

    // --- Connexions de débogage (avec les bonnes clés du fichier config) ---

    private void logAsDefaultAdmin() {
        controller.login(
                Configuration.get("default.admin.mail"),
                Configuration.get("default.admin.password")
        );
    }

    private void logAsDefaultEmployee() {
        controller.login(
                Configuration.get("default.user.mail"),
                Configuration.get("default.user.password")
        );
    }

    private void logAsDefaultClient() {
        controller.login(
                Configuration.get("default.client.mail"),
                Configuration.get("default.client.password")
        );
    }
}
