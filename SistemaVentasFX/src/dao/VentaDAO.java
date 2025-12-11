package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import ui.Venta;

public class VentaDAO {

    // Llamar al procedimiento almacenado para crear una venta
    public static int crearVenta(int customerId, int userId) {
        int saleId = -1;
        String sql = "{ call sp_create_sale_simple(?, ?, ?, ?) }";

        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, customerId); // Cliente
            cs.setInt(2, userId);     // Usuario
            cs.registerOutParameter(3, Types.NUMERIC); // total
            cs.registerOutParameter(4, Types.NUMERIC); // sale_id

            cs.execute();

            double total = cs.getDouble(3);
            saleId = cs.getInt(4);

            System.out.println("✅ Venta creada con ID " + saleId + " | Total: " + total);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saleId;
    }

 // Obtener todas las ventas con totales reales
    public static List<Venta> getAll() {
        List<Venta> lista = new ArrayList<>();
        String sql = """
            SELECT s.sale_id, s.customer_id, 
                   NVL(SUM(si.line_total), 0) AS total,
                   s.sale_date
            FROM sales s
            LEFT JOIN sale_items si ON s.sale_id = si.sale_id
            GROUP BY s.sale_id, s.customer_id, s.sale_date
            ORDER BY s.sale_id DESC
            """;
        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Venta(
                        rs.getInt("sale_id"),
                        rs.getInt("customer_id"),
                        rs.getDouble("total"),
                        rs.getTimestamp("sale_date").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
