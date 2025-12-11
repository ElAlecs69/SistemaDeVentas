package ui;

import dao.VentaDAO;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AppVentas extends Application {

    private TableView<Venta> tabla;
    private ObservableList<Venta> listaVentas;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Gestión de Ventas - Oracle JavaFX");

        tabla = new TableView<>();
        listaVentas = FXCollections.observableArrayList();

        // === Columnas ===
        TableColumn<Venta, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Venta, Integer> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colCliente.setPrefWidth(100);

        TableColumn<Venta, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(100);

        TableColumn<Venta, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFecha.setPrefWidth(200);

        tabla.getColumns().addAll(colId, colCliente, colTotal, colFecha);

        // === Botones ===
        Button btnNueva = new Button("Nueva Venta");
        Button btnRefrescar = new Button("Refrescar");

        btnNueva.setOnAction(e -> crearVenta());
        btnRefrescar.setOnAction(e -> cargarDatos());

        HBox botones = new HBox(10, btnNueva, btnRefrescar);
        botones.setPadding(new Insets(10));

        VBox root = new VBox(10, tabla, botones);
        root.setPadding(new Insets(10));

        cargarDatos();

        // === Evento de doble clic ===
        tabla.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) { // Doble clic
                Venta seleccionada = tabla.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    // Abre la ventana de detalle de venta
                    new AppDetalleVenta(seleccionada.getId()).start(new Stage());
                }
            }
        });

        stage.setScene(new Scene(root, 550, 400));
        stage.show();
    }

    private void cargarDatos() {
        listaVentas.setAll(VentaDAO.getAll());
        tabla.setItems(listaVentas);
    }

    private void crearVenta() {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Nueva Venta");
        dialog.setHeaderText("Crear nueva venta");
        dialog.setContentText("ID del cliente:");

        dialog.showAndWait().ifPresent(cliente -> {
            try {
                int clienteId = Integer.parseInt(cliente);
                int usuarioId = 1; // fijo por ahora (puedes agregar login luego)
                int nuevaVentaId = VentaDAO.crearVenta(clienteId, usuarioId);
                if (nuevaVentaId > 0) {
                    cargarDatos();
                    mostrarMensaje("Venta creada correctamente con ID: " + nuevaVentaId);
                }
            } catch (NumberFormatException ex) {
                mostrarMensaje("ID de cliente inválido.");
            }
        });
    }

    private void mostrarMensaje(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
