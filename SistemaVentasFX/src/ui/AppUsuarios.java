package ui;

import dao.UsuarioDAO;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Usuario;

public class AppUsuarios extends Application {

    private TableView<Usuario> tablaUsuarios;
    private ObservableList<Usuario> listaUsuarios;
    private UsuarioDAO dao = new UsuarioDAO();

    @Override
    public void start(Stage primaryStage) {
        Label lblTitulo = new Label("Gestión de Usuarios");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tabla
        tablaUsuarios = new TableView<>();
        TableColumn<Usuario, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> data.getValue().userIdProperty().asObject());

        TableColumn<Usuario, String> colUsuario = new TableColumn<>("Usuario");
        colUsuario.setCellValueFactory(data -> data.getValue().usernameProperty());

        TableColumn<Usuario, String> colRol = new TableColumn<>("Rol");
        colRol.setCellValueFactory(data -> data.getValue().roleProperty());

        tablaUsuarios.getColumns().addAll(colId, colUsuario, colRol);
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        listaUsuarios = FXCollections.observableArrayList(dao.getAll());
        tablaUsuarios.setItems(listaUsuarios);

        // Campos de entrada
        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Nuevo usuario");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");

        ComboBox<String> cbRol = new ComboBox<>();
        cbRol.getItems().addAll("ADMIN", "VENDEDOR");
        cbRol.setValue("VENDEDOR");

        Button btnAgregar = new Button("Agregar usuario");
        Button btnEliminar = new Button("Eliminar seleccionado");
        Button btnRefrescar = new Button("Refrescar");

        HBox boxAcciones = new HBox(10, txtUsuario, txtPassword, cbRol, btnAgregar, btnEliminar, btnRefrescar);
        boxAcciones.setAlignment(Pos.CENTER);

        btnAgregar.setOnAction(e -> {
            String u = txtUsuario.getText().trim();
            String p = txtPassword.getText().trim();
            String r = cbRol.getValue();

            if (u.isEmpty() || p.isEmpty()) {
                mostrarAlerta("Error", "Usuario y contraseña no pueden estar vacíos.", Alert.AlertType.ERROR);
                return;
            }

            dao.insert(u, p, r);
            listaUsuarios.setAll(dao.getAll());
            txtUsuario.clear();
            txtPassword.clear();
        });

        btnEliminar.setOnAction(e -> {
            Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
            if (sel != null) {
                dao.delete(sel.getUserId());
                listaUsuarios.setAll(dao.getAll());
            } else {
                mostrarAlerta("Aviso", "Selecciona un usuario para eliminar.", Alert.AlertType.WARNING);
            }
        });

        btnRefrescar.setOnAction(e -> listaUsuarios.setAll(dao.getAll()));

        VBox layout = new VBox(15, lblTitulo, tablaUsuarios, boxAcciones);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Gestión de Usuarios");
        primaryStage.show();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
