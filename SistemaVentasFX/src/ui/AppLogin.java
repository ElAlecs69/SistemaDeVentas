package ui;

import dao.UsuarioDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Usuario;

/**
 * Pantalla de Login para el sistema.
 * - Consulta users_app a través de UsuarioDAO.
 * - Si la autenticación es correcta, abre AppMenuPrincipal con username y role.
 */
public class AppLogin extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Login - Sistema de Ventas");

        Label lblTitulo = new Label("Iniciar sesión");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Usuario");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");

        Button btnLogin = new Button("Ingresar");
        btnLogin.setDefaultButton(true); // permite Enter para enviar

        Label lblMensaje = new Label();

        btnLogin.setOnAction(e -> {
            String username = txtUsuario.getText().trim();
            String password = txtPassword.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                lblMensaje.setText("⚠️ Ingresa usuario y contraseña");
                lblMensaje.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                UsuarioDAO dao = new UsuarioDAO();
                Usuario usuario = dao.login(username, password); // debe devolver un model.Usuario o null

                if (usuario != null) {
                    lblMensaje.setText("✅ Bienvenido " + usuario.getUsername() + " (" + usuario.getRole() + ")");
                    lblMensaje.setStyle("-fx-text-fill: green;");

                    // Abrir menú principal con usuario y rol
                    primaryStage.close(); // cerrar login
                    new AppMenuPrincipal(usuario.getUsername(), usuario.getRole()).start(new Stage());
                } else {
                    lblMensaje.setText("❌ Usuario o contraseña incorrectos");
                    lblMensaje.setStyle("-fx-text-fill: red;");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                lblMensaje.setText("❌ Error durante la autenticación: " + ex.getMessage());
                lblMensaje.setStyle("-fx-text-fill: red;");
            }
        });

        VBox root = new VBox(12, lblTitulo, txtUsuario, txtPassword, btnLogin, lblMensaje);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);
        root.setMinWidth(360);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
