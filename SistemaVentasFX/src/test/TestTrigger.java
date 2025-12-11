package test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import dao.ConexionBD;

public class TestTrigger {
    public static void main(String[] args) {
        try {
            Connection conn = ConexionBD.getConnection();
            Statement st = conn.createStatement();
            
            // Revisa si hay tablas de auditoría o logs
            System.out.println("=== Verificando tablas que el trigger podría afectar ===");
            
            // Busca tablas comunes de auditoría
            String[] tablasAudit = {"AUDIT_LOG", "TRIGGER_LOG", "SALE_ITEMS_LOG", "PRODUCT_LOG"};
            
            for (String tabla : tablasAudit) {
                try {
                    ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla);
                    if (rs.next()) {
                        int count = rs.getInt(1);
                        System.out.println(tabla + ": " + count + " registros");
                        
                        if (count > 0) {
                            ResultSet rs2 = st.executeQuery("SELECT * FROM " + tabla + " ORDER BY 1 DESC FETCH FIRST 3 ROWS ONLY");
                            while (rs2.next()) {
                                System.out.println("  -> " + rs2.getString(1));
                            }
                        }
                    }
                    rs.close();
                } catch (Exception e) {
                    System.out.println(tabla + ": No existe o sin acceso");
                }
            }
            
            // Revisa si el stock de productos cambió (trigger común)
            System.out.println("\n=== Verificando cambios recientes en productos ===");
            ResultSet rs = st.executeQuery("""
                SELECT product_id, name, stock, last_updated 
                FROM products 
                WHERE last_updated >= SYSDATE - 1
                ORDER BY last_updated DESC
                FETCH FIRST 5 ROWS ONLY
                """);
            
            while (rs.next()) {
                System.out.printf("Producto %d (%s): Stock=%d, Actualizado=%s%n",
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getInt("stock"),
                    rs.getTimestamp("last_updated"));
            }
            
            rs.close();
            st.close();
            ConexionBD.closeConnection();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
