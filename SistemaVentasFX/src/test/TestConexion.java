package test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import dao.ConexionBD;

public class TestConexion {
    public static void main(String[] args) {
        try {
            Connection conn = ConexionBD.getConnection();

            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, price, stock FROM products");

            System.out.println("\nListado de productos:");
            while (rs.next()) {
                System.out.printf("%-20s  $%-8.2f  stock: %d%n",
                        rs.getString("name"), rs.getDouble("price"), rs.getInt("stock"));
            }

            rs.close();
            st.close();
            ConexionBD.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
