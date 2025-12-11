package dao;

import ui.SaleItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO {

    // Obtener todos los productos de una venta (con nombre del producto)
    public static List<SaleItem> getBySaleId(int saleId) {
        List<SaleItem> lista = new ArrayList<>();
        String sql = """
            SELECT si.sale_item_id, si.sale_id, si.product_id, 
                   p.name AS product_name, si.quantity, si.unit_price, si.line_total
            FROM sale_items si
            JOIN products p ON si.product_id = p.product_id
            WHERE si.sale_id = ?
            ORDER BY si.sale_item_id
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, saleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new SaleItem(
                        rs.getInt("sale_item_id"),
                        rs.getInt("sale_id"),
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("line_total")
                ));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Insertar un nuevo producto en la venta
    public static void addItem(int saleId, int productId, int quantity, double price) {
        String sql = """
            INSERT INTO sale_items(sale_item_id, sale_id, product_id, quantity, unit_price)
            VALUES (seq_sale_item_id.NEXTVAL, ?, ?, ?, ?)
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            System.out.println("🔥 Insertando item: SaleID=" + saleId + ", ProductID=" + productId + ", Qty=" + quantity);
            
            ps.setInt(1, saleId);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setDouble(4, price);
            
            int rows = ps.executeUpdate();
            System.out.println("✅ Item insertado. Filas afectadas: " + rows);
            System.out.println("⚡ Trigger debería haberse disparado ahora...");

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar item: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
 // Eliminar un producto del detalle de venta
    public static void deleteItem(int saleItemId) {
        String sql = "DELETE FROM sale_items WHERE sale_item_id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, saleItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
