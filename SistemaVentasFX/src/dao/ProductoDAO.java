package dao;

import ui.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    // Obtener todos los productos activos
    public static List<Producto> getAll() {
        return getAllByStatus('A');
    }

    // Obtener productos por estado
    public static List<Producto> getAllByStatus(char status) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT product_id, name, price, stock FROM products WHERE status = ? ORDER BY product_id";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(status));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Producto(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                ));
            }

            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Insertar producto (activo por defecto)
    public static void insert(Producto p) {
        String sql = "INSERT INTO products (product_id, name, price, stock, status) VALUES (seq_product_id.NEXTVAL, ?, ?, ?, 'A')";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Actualizar producto
    public static void update(Producto p) {
        String sql = "UPDATE products SET name = ?, price = ?, stock = ? WHERE product_id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Desactivar producto
    public static void deactivate(int id) {
        String sql = "UPDATE products SET status = 'I' WHERE product_id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Reactivar producto
    public static void reactivate(int id) {
        String sql = "UPDATE products SET status = 'A' WHERE product_id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Obtener el precio actual de un producto por su ID
    public static double getPrecioById(int id) {
        double precio = 0.0;
        String sql = "SELECT price FROM products WHERE product_id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                precio = rs.getDouble("price");
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return precio;
    }
}
