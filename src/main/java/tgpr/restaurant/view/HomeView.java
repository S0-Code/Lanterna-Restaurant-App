package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import tgpr.restaurant.controller.HomeController;
import tgpr.restaurant.model.Global;
import tgpr.restaurant.model.Security;

import java.util.List;

import static tgpr.framework.Controller.showError;
import static tgpr.framework.Controller.showInfo;

public class HomeView extends BasicWindow {

    private final HomeController controller;


    public HomeView(HomeController controller) {
        this.controller = controller;

        setTitle("Restaurant - Page d'accueil");
        setHints(List.of(Hint.CENTERED));

        // --- Conteneur racine ---
        Panel root = new Panel();
        setComponent(root);

        new EmptySpace().addTo(root);

        // --- Boutons principaux ---
        Panel buttons = new Panel()
                .setLayoutManager(new LinearLayout(Direction.VERTICAL))
                .setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center))
                .addTo(root);

        if (!Security.isLogged()){
            Button btnLogin = new Button("Se connecter", controller::getLoginView).addTo(buttons);
            Button btnRegister = new Button("S'inscrire", controller::getRegisterView).addTo(buttons);
            new EmptySpace().addTo(buttons);
        }

        else {
            Button btnLogout = new Button("Se déconnecter", controller::logout).addTo(buttons);
        }

// Boutons encore non disponibles (affichent un message TODO)
        new Button("Réserver une table", controller::getReservationView).addTo(buttons);
        new Button("Faire une commande", controller::getCreateOrderView).addTo(buttons);
        new EmptySpace().addTo(buttons);
// Boutons encore non disponibles (affichent un message TODO)
        new Button("Parcourir la carte", controller::getDisplayMenuView).addTo(buttons);
        new Button("Mon panier", controller::getMyCartView).addTo(buttons);
        new Button("mes commandes", controller::getDisplayOrderView).addTo(buttons);
        new EmptySpace().addTo(buttons);

        new Button("Réinitialiser la BD", this::seedData).addTo(buttons);
        new Button("Quitter", controller::exit).addTo(buttons);
        new EmptySpace().addTo(buttons);

        // --- Date simulée ---
        Panel panelDate = new Panel(new GridLayout(2));
        panelDate.addComponent(new Label("Date/Heure : "));

        TextBox txtDateTime = new TextBox(
                Global.getTime().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm"))
        ).addTo(panelDate);

// Bouton pour modifier la date simulée
        Button btnSetTime = new Button("Modifier la date/heure", () -> {
            try {
                var formatter = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm");
                var newTime = java.time.LocalDateTime.parse(txtDateTime.getText(), formatter);
                Global.setTime(newTime);
                showInfo("Heure simulée définie à : " + newTime.format(formatter));
            } catch (Exception e) {
                showError("Format invalide. Utilisez : dd-MM-yyyy / HH:mm");
            }
        }).addTo(panelDate);

// Bouton pour revenir à la vraie heure
        Button btnResetTime = new Button("Revenir à la date et l'heure réelles", () -> {
            Global.resetTime();
            txtDateTime.setText(Global.getTime().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm")));
            showInfo("Heure réelle rétablie");
        }).addTo(panelDate);

        root.addComponent(panelDate);

    }

    private void seedData() {
        Global.seedData();
    }

    public void showAccessDeniedPopup() {
        BasicWindow popup = new BasicWindow("Accès refusé");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        panel.addComponent(new Label("Vous n’avez pas les droits pour créer une commande."));
        panel.addComponent(new EmptySpace());
        panel.addComponent(new Button("OK", popup::close));

        popup.setComponent(panel);
        popup.setHints(java.util.List.of(Window.Hint.CENTERED));

        // ✅ Ici, la vue est attachée -> getTextGUI() n'est plus null
        var gui = this.getTextGUI();
        if (gui != null) {
            gui.addWindowAndWait(popup);
        }
    }




}