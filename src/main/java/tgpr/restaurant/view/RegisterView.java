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

    private final TextBox txtLastName;
    private final TextBox txtFirstName;
    private final TextBox txtEmail;
    private final TextBox txtPassword;
    private final TextBox txtPasswordConfirm;
    private final TextBox txtPhone;
    private final ComboBox<User.Role> cboRole;

    private final Label errLastName;
    private final Label errFirstName;
    private final Label errEmail;
    private final Label errPassword;
    private final Label errPasswordConfirm;
    private final Label errPhone;
    private final Label errRole;

    private final Button btnAddUpdate;

    private final User user;

    public RegisterView(RegisterController controller, User user) {
        super((user == null ? "Add " : "Update ") + "User");

        this.user = user;
        this.controller = controller;

        setHints(List.of(Hint.CENTERED, Hint.FIXED_SIZE));
        setCloseWindowWithEscape(true);
        setFixedSize(new TerminalSize(70, 20));

        Panel root = new Panel();
        root.setLayoutManager(new GridLayout(2).setTopMarginSize(1));

        // last_name
        new Label("Last Name:").addTo(root);
        txtLastName = new TextBox(new TerminalSize(20, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errLastName = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // first_name
        new Label("First Name:").addTo(root);
        txtFirstName = new TextBox(new TerminalSize(20, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errFirstName = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // email
        new Label("Email:").addTo(root);
        txtEmail = new TextBox(new TerminalSize(25, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errEmail = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // password
        new Label("Password:").addTo(root);
        txtPassword = new TextBox(new TerminalSize(20, 1))
                .addTo(root)
                .setMask('*')
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errPassword = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // confirm password
        new Label("Confirm Password:").addTo(root);
        txtPasswordConfirm = new TextBox(new TerminalSize(20, 1))
                .addTo(root)
                .setMask('*')
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errPasswordConfirm = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // phone
        new Label("Phone (BE):").addTo(root);
        txtPhone = new TextBox(new TerminalSize(15, 1))
                .addTo(root)
                .setTextChangeListener((txt, byUser) -> validate());
        new EmptySpace().addTo(root);
        errPhone = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // role
        new Label("Role:").addTo(root);
        cboRole = new ComboBox<>(User.Role.valueOfIgnoreCase("client"), User.Role.valueOfIgnoreCase("employee"), User.Role.valueOfIgnoreCase("boss"))
                .addTo(root)
                .setPreferredSize(new TerminalSize(15, 1));
        cboRole.addListener((selectedIndex, previousSelection, changedByUserInteraction) -> validate());
        new EmptySpace().addTo(root);
        errRole = new Label("").addTo(root).setForegroundColor(TextColor.ANSI.RED);

        // blocked
        new Label("Blocked:").addTo(root);
        CheckBox chkBlocked = new CheckBox().addTo(root);

        new EmptySpace().addTo(root);
        new EmptySpace().addTo(root);

        // Buttons
        var buttons = new Panel().addTo(root).setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        btnAddUpdate = new Button(user == null ? "Add" : "Update", this::add).addTo(buttons);
        new Button("Cancel", this::close).addTo(buttons);

        setComponent(root);

        // Load user data if updating
        if (user != null) {
            txtLastName.setText(ifNull(user.getLastName(), ""));
            txtFirstName.setText(ifNull(user.getFirstName(), ""));
            txtEmail.setText(ifNull(user.getEmail(), ""));
            txtPhone.setText(ifNull(user.getPhone(), ""));
            cboRole.setSelectedItem(user.getRole());
            chkBlocked.setChecked(user.getBlocked());
        }
    }

    private boolean validate() {
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        String passwordRegex = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$";
        String phoneRegex = "^(\\+32|0)4\\d{8}$";

        boolean valid = true;

        // Nom
        if (txtLastName.getText().length() < 2) {
            errLastName.setText("At least 2 chars");
            valid = false;
        } else {
            errLastName.setText("");
        }

        // Prénom
        if (txtFirstName.getText().length() < 2) {
            errFirstName.setText("At least 2 chars");
            valid = false;
        } else {
            errFirstName.setText("");
        }

        // Email
        if (!txtEmail.getText().matches(emailRegex)) {
            errEmail.setText("Invalid email");
            valid = false;
        } else {
            errEmail.setText("");
        }

        // Mot de passe : requis si création ou si modifié
        String pwd = txtPassword.getText();
        String pwdConfirm = txtPasswordConfirm.getText();

        if (user == null || !pwd.isEmpty() || !pwdConfirm.isEmpty()) {
            if (!pwd.matches(passwordRegex)) {
                errPassword.setText("Weak password");
                valid = false;
            } else {
                errPassword.setText("");
            }

            if (!pwd.equals(pwdConfirm)) {
                errPasswordConfirm.setText("Passwords differ");
                valid = false;
            } else {
                errPasswordConfirm.setText("");
            }
        } else {
            errPassword.setText("");
            errPasswordConfirm.setText("");
        }

        // Téléphone
        if (!txtPhone.getText().isEmpty() && !txtPhone.getText().matches(phoneRegex)) {
            errPhone.setText("Invalid BE phone");
            valid = false;
        } else {
            errPhone.setText("");
        }

        // Rôle
        User.Role selectedRole = cboRole.getSelectedItem();
        if (!isValidRole(selectedRole)) {
            errRole.setText("Invalid role");
            valid = false;
        } else {
            errRole.setText("");
        }

        return valid;
    }

    private void add() {
        if (!validate()) {
            System.out.println("not valid");
            return; // stop si invalides
        }

        controller.save(
                txtLastName.getText(),
                txtFirstName.getText(),
                txtEmail.getText(),
                txtPassword.getText(),
                cboRole.getSelectedItem()
        );
    }

    private boolean isValidRole(User.Role role) {
        return role != null;
    }
}