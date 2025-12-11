package test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ConnectionTest {
    public static void main(String[] args) {
        String url = "jdbc:oracle:thin:@localhost:1521/xepdb1";
        String user = "hr";
        String password = "123";

        try {
            // Cargar el driver de Oracle
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // Crear conexión
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Conexión exitosa a Oracle!");

            // Probar una consulta simple
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT product_id, name, price, stock FROM products");

            System.out.println("\nProductos disponibles:");
            while (rs.next()) {
                int id = rs.getInt("product_id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");
                System.out.println(id + " - " + name + " ($" + price + ") stock: " + stock);
            }

            // Cerrar recursos
            rs.close();
            st.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
