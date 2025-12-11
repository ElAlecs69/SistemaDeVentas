package dao;

import model.DetalleVenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAO {

    public static List<DetalleVenta> getBySaleId(int saleId) {
        List<DetalleVenta> lista = new ArrayList<>();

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
                lista.add(new DetalleVenta(
                        rs.getInt("sale_item_id"),
                        rs.getInt("sale_id"),
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("line_total")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
}
