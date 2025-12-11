package ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AppMenuPrincipal extends Application {

    private String username;
    private String role;

    // 🔹 Constructor vacío (JavaFX lo necesita)
    public AppMenuPrincipal() {
        this.username = "Invitado";
        this.role = "ADMIN";
    }

    // 🔹 Constructor usado desde el login
    public AppMenuPrincipal(String username, String role) {
        this.username = username;
        this.role = role;
    }

    @Override
    public void start(Stage primaryStage) {
        Label lblBienvenida = new Label("Bienvenido, " + username + " (" + role + ")");
        lblBienvenida.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button btnProductos = new Button("Gestión de Productos");
        Button btnVentas = new Button("Gestión de Ventas");
        Button btnReportes = new Button("Reportes de Ventas");
        Button btnUsuarios = new Button("Gestión de Usuarios");
        Button btnCerrarSesion = new Button("Cerrar Sesión");

        btnProductos.setPrefWidth(200);
        btnVentas.setPrefWidth(200);
        btnReportes.setPrefWidth(200);
        btnUsuarios.setPrefWidth(200);
        btnCerrarSesion.setPrefWidth(200);

        if (!"ADMIN".equalsIgnoreCase(role)) {
            btnUsuarios.setDisable(true);
        }

        btnProductos.setOnAction(e -> new AppProductos().start(new Stage()));
        btnVentas.setOnAction(e -> new AppVentas().start(new Stage()));
        btnReportes.setOnAction(e -> new AppReporteVentas().start(new Stage()));
        btnUsuarios.setOnAction(e -> new AppUsuarios().start(new Stage()));

        btnCerrarSesion.setOnAction(e -> {
            primaryStage.close();
            new AppLogin().start(new Stage());
        });

        VBox layout = new VBox(15, lblBienvenida, btnProductos, btnVentas, btnReportes, btnUsuarios, btnCerrarSesion);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f4f4f4;");

        Scene scene = new Scene(layout, 400, 400);
        primaryStage.setTitle("Menú Principal");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
