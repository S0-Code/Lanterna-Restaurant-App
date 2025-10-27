package tgpr.restaurant.view;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import tgpr.restaurant.controller.DisplayOrderController;

import java.util.Collections;

public class DisplayOrderView extends BasicWindow {
    private final Panel panel;
    public DisplayOrderView(DisplayOrderController controller) {

        super("TGPR Restaurant");

        // === FOND BLEU CENTRÉ ===
        Panel background = new Panel(new BorderLayout());
        background.setPreferredSize(new TerminalSize(100, 30)); // ajuste selon la taille de ton terminal
        background.setLayoutManager(new BorderLayout());


        // === PANNEAU PRINCIPAL GRIS AVEC CADRE ===
        panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        panel.setPreferredSize(new TerminalSize(80, 22));
        panel.withBorder(Borders.singleLine("RestaurantApp"));

        // --- En-tête ---
        panel.addComponent(new Label("Restaurant (Diop, Awa - Client) - Date simulée: 23/09/2025 12:30")
                .setForegroundColor(TextColor.ANSI.WHITE));
        panel.addComponent(new Label("Utilisateur   Navigation")
                .setForegroundColor(TextColor.ANSI.WHITE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // --- Section RÉSERVATIONS ---
        panel.addComponent(new Label("RESERVATIONS")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        CheckBox cbReservations = new CheckBox("Afficher toutes les réservations (y compris passées et avec commande)");
        cbReservations.setChecked(true);
        panel.addComponent(cbReservations);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        Table<String> reservationsTable = new Table<>("Table", "Service", "Date", "Pers.", "En ligne");
        reservationsTable.setPreferredSize(new TerminalSize(60, 3));
        panel.addComponent(reservationsTable);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        panel.addComponent(new Label("<Nouvelle réservation>")
                .setForegroundColor(TextColor.ANSI.RED));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // --- Section COMMANDES ---
        panel.addComponent(new Label("COMMANDES")
                .setForegroundColor(TextColor.ANSI.BLUE)
                .addStyle(SGR.UNDERLINE));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        CheckBox cbCommandes = new CheckBox("Afficher aussi les commandes terminées (payées)");
        cbCommandes.setChecked(false);
        panel.addComponent(cbCommandes);
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        Table<String> commandesTable = new Table<>("Date", "Table", "Service", "Pers.", "Type", "En ligne", "Montant", "Paiement");
        commandesTable.setPreferredSize(new TerminalSize(60, 3));
        panel.addComponent(commandesTable);

        // --- Ajout du panneau principal dans un cadre centré ---
        background.addComponent(panel, BorderLayout.Location.CENTER);
        setComponent(background);
        this.setHints(Collections.singletonList(Window.Hint.CENTERED));
    }
}