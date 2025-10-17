package tgpr.restaurant.view;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.DialogWindow;
import tgpr.restaurant.controller.ReservationController;
import tgpr.restaurant.model.Table;

import java.util.List;

public class ReservationView extends DialogWindow {

    private final ReservationController controller;

    private TextBox txtNombrePersonnes;
    private ComboBox<String> cboService;
    private ComboBox<String> cboTable;

    public ReservationView(ReservationController controller) {
        super("Réserver une table");

        this.controller = controller;
        setHints(List.of(Window.Hint.EXPANDED));

        var root = createPanel();
        setComponent(root);

        refresh();
    }

    private Panel createPanel() {
        var panel = new Panel(new GridLayout(2));

        // --- Nombre de personnes ---
        panel.addComponent(new Label("Nombre de personnes :"));
        txtNombrePersonnes = new TextBox("1");
        panel.addComponent(txtNombrePersonnes);

        // --- Service ---
        panel.addComponent(new Label("Service :"));
        cboService = new ComboBox<>("Midi", "Soir");
        cboService.setSelectedItem("Midi");
        panel.addComponent(cboService);

        // --- Table assignée ---
        panel.addComponent(new Label("Table assignée :"));
        cboTable = new ComboBox<>();
        panel.addComponent(cboTable);

        return panel;
    }

    private void refresh() {
        // On récupère la liste des tables depuis le modèle
        List<Table> tables = Table.getAll();
        cboTable.clearItems();

        for (Table table : tables) {
            cboTable.addItem("Table "+ table.getId() + " ("+table.getCapacity()+")");
        }
    }
}
