package ui;

import dao.ProductoDAO;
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

public class AppProductos extends Application {

    private TableView<Producto> tabla;
    private ObservableList<Producto> listaProductos;
    private boolean mostrandoInactivos = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Inventario de Productos - Oracle JavaFX");

        tabla = new TableView<>();
        listaProductos = FXCollections.observableArrayList();

        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(150);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setPrefWidth(100);

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStock.setPrefWidth(80);

        tabla.getColumns().addAll(colId, colNombre, colPrecio, colStock);

        Button btnNuevo = new Button("Nuevo");
        Button btnEditar = new Button("Editar");
        Button btnEliminar = new Button("Desactivar");
        Button btnRefrescar = new Button("Refrescar");
        Button btnVerInactivos = new Button("Ver Inactivos");
        Button btnReactivar = new Button("Reactivar");

        btnNuevo.setOnAction(e -> agregarProducto());
        btnEditar.setOnAction(e -> editarProducto());
        btnEliminar.setOnAction(e -> desactivarProducto());
        btnRefrescar.setOnAction(e -> cargarDatos());
        btnVerInactivos.setOnAction(e -> alternarVista(btnVerInactivos, btnReactivar));
        btnReactivar.setOnAction(e -> reactivarProducto());

        HBox botones = new HBox(10, btnNuevo, btnEditar, btnEliminar, btnReactivar, btnVerInactivos, btnRefrescar);
        botones.setPadding(new Insets(10));

        VBox root = new VBox(10, tabla, botones);
        root.setPadding(new Insets(10));

        cargarDatos();

        stage.setScene(new Scene(root, 600, 400));
        stage.show();

        // Inicialmente ocultar botón de reactivación
        btnReactivar.setVisible(false);
    }

    private void cargarDatos() {
        listaProductos.setAll(ProductoDAO.getAllByStatus(mostrandoInactivos ? 'I' : 'A'));
        tabla.setItems(listaProductos);
    }

    private void agregarProducto() {
        Producto nuevo = mostrarFormulario(null);
        if (nuevo != null) {
            ProductoDAO.insert(nuevo);
            cargarDatos();
        }
    }

    private void editarProducto() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un producto para editar.");
            return;
        }
        Producto editado = mostrarFormulario(seleccionado);
        if (editado != null) {
            ProductoDAO.update(editado);
            cargarDatos();
        }
    }

    private void desactivarProducto() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un producto para desactivar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desactivar el producto '" + seleccionado.getNombre() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            ProductoDAO.deactivate(seleccionado.getId());
            cargarDatos();
            mostrarAlerta("Producto desactivado correctamente.");
        }
    }

    private void reactivarProducto() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un producto para reactivar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Reactivar el producto '" + seleccionado.getNombre() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            ProductoDAO.reactivate(seleccionado.getId());
            cargarDatos();
            mostrarAlerta("Producto reactivado correctamente.");
        }
    }

    private void alternarVista(Button btnVerInactivos, Button btnReactivar) {
        mostrandoInactivos = !mostrandoInactivos;
        btnVerInactivos.setText(mostrandoInactivos ? "Ver Activos" : "Ver Inactivos");
        btnReactivar.setVisible(mostrandoInactivos);
        cargarDatos();
    }

    private Producto mostrarFormulario(Producto p) {
        Dialog<Producto> dialog = new Dialog<>();
        dialog.setTitle(p == null ? "Nuevo producto" : "Editar producto");

        Label lblNombre = new Label("Nombre:");
        TextField txtNombre = new TextField();
        Label lblPrecio = new Label("Precio:");
        TextField txtPrecio = new TextField();
        Label lblStock = new Label("Stock:");
        TextField txtStock = new TextField();

        if (p != null) {
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtStock.setText(String.valueOf(p.getStock()));
        }

        VBox vbox = new VBox(8, lblNombre, txtNombre, lblPrecio, txtPrecio, lblStock, txtStock);
        vbox.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(vbox);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        dialog.setResultConverter(b -> {
            if (b == btnGuardar) {
                try {
                    String nombre = txtNombre.getText();
                    double precio = Double.parseDouble(txtPrecio.getText());
                    int stock = Integer.parseInt(txtStock.getText());
                    return new Producto(p == null ? 0 : p.getId(), nombre, precio, stock);
                } catch (Exception ex) {
                    mostrarAlerta("Datos inválidos. Verifica precio y stock.");
                }
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
