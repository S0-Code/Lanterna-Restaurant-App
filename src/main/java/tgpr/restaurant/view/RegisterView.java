package tgpr.restaurant.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.RegisterController;
import tgpr.restaurant.model.User;

import java.util.List;

import static tgpr.framework.Tools.ifNull;

public class RegisterView extends DialogWindow {

    private final RegisterController controller;

    private final TextBox txtNom;
    private final TextBox txtPrenom;
    private final TextBox txtEmail;
    private final TextBox txtMotDePasse;
    private final TextBox txtConfirmation;
    private final TextBox txtTelephone;

    private final Label errNom;
    private final Label errPrenom;
    private final Label errEmail;
    private final Label errMotDePasse;
    private final Label errConfirmation;
    private final Label errTelephone;

    private final User user;

    public RegisterView(RegisterController controller, User user) {
        super("Inscription Restaurant"); // Titre identique à la maquette prof

        this.user = user;
        this.controller = controller;

        setHints(List.of(Hint.CENTERED, Hint.FIXED_SIZE));
        setCloseWindowWithEscape(true);
        setFixedSize(new TerminalSize(60, 15));


        Panel root = new Panel();
        root.setLayoutManager(new GridLayout(2).setTopMarginSize(1));

        // Nom
        new Label("Nom :").addTo(root);
        txtNom = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errNom = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Prénom
        new Label("Prénom :").addTo(root);
        txtPrenom = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errPrenom = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Email
        new Label("E-mail :").addTo(root);
        txtEmail = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errEmail = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Mot de passe
        new Label("Mot de passe :").addTo(root);
        txtMotDePasse = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setMask('*')
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errMotDePasse = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Confirmation mot de passe
        new Label("Confirmation :").addTo(root);
        txtConfirmation = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setMask('*')
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errConfirmation = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Téléphone
        new Label("Téléphone (BE):").addTo(root);
        txtTelephone = new TextBox(new TerminalSize(30, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errTelephone = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // Centrage des boutons
        new EmptySpace().addTo(root);

// Panneau horizontal centré
        Panel pnlButtons = new Panel(new LinearLayout(Direction.HORIZONTAL));
        pnlButtons.setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2));
        new Button("S'inscrire", this::ajouter).addTo(pnlButtons);
        new Button("Retour", this::retour).addTo(pnlButtons);
        new Button("Quitter", this::close).addTo(pnlButtons);

        root.addComponent(pnlButtons, GridLayout.createHorizontallyFilledLayoutData(2));
        setComponent(root);


        if (user != null) {
            txtNom.setText(ifNull(user.getLastName(), ""));
            txtPrenom.setText(ifNull(user.getFirstName(), ""));
            txtEmail.setText(ifNull(user.getEmail(), ""));
            txtTelephone.setText(ifNull(user.getPhone(), ""));
        }
    }

    private boolean validate() {
        boolean valide = true;

        // Nom
        if (txtNom.getText().trim().length() < 2) {
            errNom.setText("Nom trop court (min. 2 caractères)");
            valide = false;
        } else {
            errNom.setText("");
        }

        // Prénom
        if (txtPrenom.getText().trim().length() < 2) {
            errPrenom.setText("Prénom trop court (min. 2 caractères)");
            valide = false;
        } else {
            errPrenom.setText("");
        }

        // Email
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            errEmail.setText("Email requis");
            valide = false;
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            errEmail.setText("Email invalide (doit contenir @ et .)");
            valide = false;
        } else {
            errEmail.setText("");
        }

        // Mot de passe
        String password = txtMotDePasse.getText();
        if (password.isEmpty()) {
            errMotDePasse.setText("Mot de passe requis");
            valide = false;
        } else if (password.length() < 8 ||
                !password.matches(".*[A-Z].*") ||
                !password.matches(".*[0-9].*") ||
                !password.matches(".*[^A-Za-z0-9].*")) {
            errMotDePasse.setText("8 caractères min., 1 maj., 1 chiffre, 1 symbole");
            valide = false;
        } else {
            errMotDePasse.setText("");
        }

        // Confirmation mot de passe
        String confirmation = txtConfirmation.getText();
        if (!confirmation.equals(password)) {
            errConfirmation.setText("Les mots de passe ne correspondent pas");
            valide = false;
        } else {
            errConfirmation.setText("");
        }

        // Téléphone (optionnel)
        String tel = txtTelephone.getText().trim();
        if (!tel.isEmpty() && !tel.matches("^(\\+32|0)\\d{8,9}$")) {
            errTelephone.setText("Format de téléphone BE invalide");
            valide = false;
        } else {
            errTelephone.setText("");
        }

        return valide;
    }



    private void ajouter() {
        if (!validate()) return;
        controller.save(
                txtNom.getText(),
                txtPrenom.getText(),
                txtEmail.getText(),
                txtMotDePasse.getText(),
                User.Role.Client,
                txtTelephone.getText()
        );

    }

    private void retour() {
        // Logique pour revenir au menu précédent ou à la vue antérieure
        this.close(); // À adapter pour la navigation souhaitée
    }
}
