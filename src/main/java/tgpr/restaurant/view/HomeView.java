package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import tgpr.restaurant.controller.HomeController;
import tgpr.restaurant.model.Security;

import java.util.List;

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
        new EmptySpace().addTo(buttons);
// Boutons encore non disponibles (affichent un message TODO)
        new Button("Parcourir la carte", controller::getDisplayMenuView).addTo(buttons);
        new Button("Mon panier", controller::getMyCartView).addTo(buttons);
        new EmptySpace().addTo(buttons);

        new Button("Réinitialiser la BD", this::seedData).addTo(buttons);
        new Button("Quitter", controller::exit).addTo(buttons);
        new EmptySpace().addTo(buttons);

        // --- Date simulée ---
        Panel panelDate = new Panel(new GridLayout(2));
        panelDate.addComponent(new Label("Date/Heure : "));
        panelDate.addComponent(
                new TextBox(java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy / HH:mm")))
                        .setReadOnly(true)
                        .setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center))
        );
        root.addComponent(panelDate);
    }

    private void seedData() {
        controller.seedData();
//        btnLogin.takeFocus();
    }
}

