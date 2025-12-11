package dao;

import java.sql.*;
import model.Usuario;
import util.DatabaseConnection;

public class UsuarioDAO {

    public Usuario login(String username, String password) {
        Usuario usuario = null;

        String sql = "SELECT user_id, username, full_name, role FROM users_app WHERE username = ? AND password_hash = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                usuario = new Usuario(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("role")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return usuario;
    }
}
