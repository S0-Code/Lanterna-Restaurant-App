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
        if (txtNom.getText().trim().isEmpty()) {
            errNom.setText("Nom requis");
            valide = false;
        } else {
            errNom.setText("");
        }

        // Prénom
        if (txtPrenom.getText().trim().isEmpty()) {
            errPrenom.setText("Prénom requis");
            valide = false;
        } else {
            errPrenom.setText("");
        }

        // Email
        if (txtEmail.getText().trim().isEmpty()) {
            errEmail.setText("Email requis");
            valide = false;
        } else {
            errEmail.setText("");
        }

        // Mot de passe
        if (txtMotDePasse.getText().isEmpty()) {
            errMotDePasse.setText("Mot de passe requis");
            valide = false;
        } else {
            errMotDePasse.setText("");
        }

        // Confirmation mot de passe
        if (txtConfirmation.getText().isEmpty()) {
            errConfirmation.setText("Confirmation requise");
            valide = false;
        } else {
            errConfirmation.setText("");
        }

        // Téléphone
        if (txtTelephone.getText().isEmpty()) {
            errTelephone.setText("Téléphone requis");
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
                User.Role.Client   // Le rôle est forcé à CLIENT
        );
    }

    private void retour() {
        // Logique pour revenir au menu précédent ou à la vue antérieure
        this.close(); // À adapter pour la navigation souhaitée
    }
}
