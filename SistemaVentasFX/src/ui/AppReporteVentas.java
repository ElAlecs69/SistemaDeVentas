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

public class AppReporteVentas extends Application {

    private TableView<Venta> tabla;
    private ObservableList<Venta> listaVentas;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Reporte de Ventas - Oracle JavaFX");

        tabla = new TableView<>();
        listaVentas = FXCollections.observableArrayList();

        // === Columnas ===
        TableColumn<Venta, Integer> colId = new TableColumn<>("Venta ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        TableColumn<Venta, Integer> colCliente = new TableColumn<>("Cliente ID");
        colCliente.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colCliente.setPrefWidth(100);

        TableColumn<Venta, Double> colTotal = new TableColumn<>("Total ($)");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(100);

        TableColumn<Venta, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFecha.setPrefWidth(200);

        tabla.getColumns().addAll(colId, colCliente, colTotal, colFecha);

        Button btnRefrescar = new Button("Refrescar");
        Button btnVerDetalle = new Button("Ver Detalle");
        Button btnReporte = new Button("Exportar a PDF");

        btnRefrescar.setOnAction(e -> cargarDatos());
        btnVerDetalle.setOnAction(e -> verDetalle());
        btnReporte.setOnAction(e -> {
            try {
                String ruta = System.getProperty("user.home") + "/Reporte_Ventas.pdf";
                util.ReporteVentasPDF.generarReporte(ruta);
                mostrarMensaje("✅ Reporte PDF generado en:\n" + ruta);
            } catch (Exception ex) {
                ex.printStackTrace();
                mostrarMensaje("⚠️ Error al generar el reporte PDF.");
            }
        });

        HBox botones = new HBox(10, btnRefrescar, btnVerDetalle, btnReporte);
        botones.setPadding(new Insets(10));

        VBox root = new VBox(10, tabla, botones);
        root.setPadding(new Insets(10));

        cargarDatos();

        stage.setScene(new Scene(root, 600, 400));
        stage.show();
    }

    private void cargarDatos() {
        listaVentas.setAll(VentaDAO.getAll());
        tabla.setItems(listaVentas);
    }

    private void verDetalle() {
        Venta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una venta para ver el detalle.");
            return;
        }
        new AppDetalleVenta(seleccionada.getId()).start(new Stage());
    }

    private void mostrarMensaje(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
