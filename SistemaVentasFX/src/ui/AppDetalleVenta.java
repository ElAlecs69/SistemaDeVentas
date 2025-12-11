package ui;

import dao.SaleItemDAO;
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

public class AppDetalleVenta extends Application {

    private TableView<SaleItem> tabla;
    private ObservableList<SaleItem> listaItems;
    private int saleId;

    public AppDetalleVenta(int saleId) {
        this.saleId = saleId;
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Detalle de Venta #" + saleId);

        tabla = new TableView<>();
        listaItems = FXCollections.observableArrayList();

        // === Columnas ===
        TableColumn<SaleItem, String> colProd = new TableColumn<>("Producto");
        colProd.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colProd.setPrefWidth(200);

        TableColumn<SaleItem, Integer> colCant = new TableColumn<>("Cantidad");
        colCant.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colCant.setPrefWidth(100);

        TableColumn<SaleItem, Double> colPrecio = new TableColumn<>("Precio Unitario");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colPrecio.setPrefWidth(120);

        TableColumn<SaleItem, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        colTotal.setPrefWidth(120);

        tabla.getColumns().addAll(colProd, colCant, colPrecio, colTotal);

        // === Botones ===
        Button btnAgregar = new Button("Agregar Producto");
        Button btnEliminar = new Button("Eliminar Producto");
        Button btnRefrescar = new Button("Refrescar");

        btnAgregar.setOnAction(e -> agregarProducto());
        btnEliminar.setOnAction(e -> eliminarProducto());
        btnRefrescar.setOnAction(e -> cargarDatos());

        HBox botones = new HBox(10, btnAgregar, btnEliminar, btnRefrescar);
        botones.setPadding(new Insets(10));

        VBox root = new VBox(10, tabla, botones);
        root.setPadding(new Insets(10));

        cargarDatos();

        stage.setScene(new Scene(root, 600, 400));
        stage.show();
    }

    private void cargarDatos() {
        listaItems.setAll(SaleItemDAO.getBySaleId(saleId));
        tabla.setItems(listaItems);
    }

    private void agregarProducto() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Agregar Producto a Venta");

        ComboBox<String> cmbProducto = new ComboBox<>();
        ProductoDAO.getAll().forEach(p -> cmbProducto.getItems().add(p.getId() + " - " + p.getNombre()));

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Cantidad");

        VBox vbox = new VBox(8, new Label("Producto:"), cmbProducto,
                new Label("Cantidad:"), txtCantidad);
        vbox.setPadding(new Insets(10));

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    String prodSel = cmbProducto.getValue();
                    if (prodSel == null) {
                        mostrarMensaje("Selecciona un producto válido.");
                        return null;
                    }

                    int productId = Integer.parseInt(prodSel.split(" - ")[0]);
                    int cantidad = Integer.parseInt(txtCantidad.getText());
                    double precio = ProductoDAO.getPrecioById(productId);

                    SaleItemDAO.addItem(saleId, productId, cantidad, precio);
                    cargarDatos();
                    mostrarMensaje("Producto agregado correctamente: " + prodSel);
                } catch (Exception ex) {
                    mostrarMensaje("Datos inválidos o incompletos.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void eliminarProducto() {
        SaleItem seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un producto para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el producto '" + seleccionado.getProductName() + "' de la venta?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            SaleItemDAO.deleteItem(seleccionado.getId());
            cargarDatos();
            mostrarMensaje("Producto eliminado correctamente.");
        }
    }

    private void mostrarMensaje(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
