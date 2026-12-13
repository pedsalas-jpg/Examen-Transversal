package cl.duoc.gestor.reservahotel.dao;

import cl.duoc.gestor.reservahotel.db.DatabaseConnection;
import cl.duoc.gestor.reservahotel.model.Huesped;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HuespedDAO {

    public List<Huesped> listarTodos() throws SQLException {
        String sql = "SELECT id, rut, nombre, telefono FROM huesped ORDER BY nombre ASC";
        List<Huesped> huespedes = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                huespedes.add(mapearHuesped(rs));
            }
        }
        return huespedes;
    }

    public Huesped buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, rut, nombre, telefono FROM huesped WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearHuesped(rs);
                }
            }
        }
        return null;
    }

    public Huesped buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT id, rut, nombre, telefono FROM huesped WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearHuesped(rs);
                }
            }
        }
        return null;
    }

    public Huesped insertar(Huesped huesped) throws SQLException {
        String sql = "INSERT INTO huesped (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, huesped.getRut().trim());
            ps.setString(2, huesped.getNombre().trim());
            ps.setString(3, huesped.getTelefono().trim());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    huesped.setId(keys.getInt(1));
                }
            }
        }
        return huesped;
    }

    private Huesped mapearHuesped(ResultSet rs) throws SQLException {
        return new Huesped(
                rs.getInt("id"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );
    }
}
