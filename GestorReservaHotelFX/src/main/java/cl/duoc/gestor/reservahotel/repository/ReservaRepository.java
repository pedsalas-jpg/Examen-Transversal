package cl.duoc.gestor.reservahotel.repository;

import cl.duoc.gestor.reservahotel.db.DatabaseConnection;
import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;
import cl.duoc.gestor.reservahotel.model.Huesped;
import cl.duoc.gestor.reservahotel.model.Reserva;
import cl.duoc.gestor.reservahotel.model.ReservaEstandar;
import cl.duoc.gestor.reservahotel.model.ReservaSuite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservaRepository {

    public List<Huesped> listarHuespedes() throws SQLException {
        List<Huesped> huespedes = new ArrayList<>();
        String sql = "SELECT id, rut, nombre, telefono FROM huesped ORDER BY nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                huespedes.add(new Huesped(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        }
        return huespedes;
    }

    public Huesped crearHuesped(String rut, String nombre, String telefono) throws SQLException {
        String rutLimpio = rut == null ? "" : rut.trim();
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String telefonoLimpio = telefono == null ? "" : telefono.trim();

        if (rutLimpio.isEmpty() || nombreLimpio.isEmpty()) {
            throw new IllegalArgumentException("Debes ingresar el RUT y el nombre del huésped.");
        }

        String sql = "INSERT INTO huesped (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, rutLimpio);
            stmt.setString(2, nombreLimpio);
            stmt.setString(3, telefonoLimpio);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                int nuevoId = keys.next() ? keys.getInt(1) : 0;
                return new Huesped(nuevoId, rutLimpio, nombreLimpio, telefonoLimpio);
            }
        }
    }

    public List<Reserva> listarReservas() throws SQLException, ReservaInvalidaException {
        List<Reserva> reservas = new ArrayList<>();
        String sql = """
                SELECT r.id, r.nro_habitacion, r.tipo, r.noches, r.tarifa_noche,
                       h.id AS huesped_id, h.rut, h.nombre, h.telefono
                FROM reserva r
                JOIN huesped h ON r.huesped_id = h.id
                ORDER BY r.id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Huesped huesped = new Huesped(
                        rs.getInt("huesped_id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                int id = rs.getInt("id");
                String nroHabitacion = rs.getString("nro_habitacion");
                String tipo = rs.getString("tipo");
                int noches = rs.getInt("noches");
                int tarifaNoche = rs.getInt("tarifa_noche");

                Reserva reserva = "SUITE".equalsIgnoreCase(tipo)
                        ? new ReservaSuite(id, nroHabitacion, noches, tarifaNoche, huesped)
                        : new ReservaEstandar(id, nroHabitacion, noches, tarifaNoche, huesped);

                reservas.add(reserva);
            }
        }
        return reservas;
    }

    public void crearReserva(Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reserva (huesped_id, nro_habitacion, tipo, noches, tarifa_noche) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reserva.getHuesped().getId());
            stmt.setString(2, reserva.getNroHabitacion());
            stmt.setString(3, reserva.getTipo());
            stmt.setInt(4, reserva.getNoches());
            stmt.setInt(5, reserva.getTarifaNoche());
            stmt.executeUpdate();
        }
    }

    public void actualizarReserva(Reserva reserva) throws SQLException {
        String sql = "UPDATE reserva SET huesped_id = ?, nro_habitacion = ?, tipo = ?, noches = ?, tarifa_noche = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reserva.getHuesped().getId());
            stmt.setString(2, reserva.getNroHabitacion());
            stmt.setString(3, reserva.getTipo());
            stmt.setInt(4, reserva.getNoches());
            stmt.setInt(5, reserva.getTarifaNoche());
            stmt.setInt(6, reserva.getId());
            stmt.executeUpdate();
        }
    }

    public void eliminarReserva(int idReserva) throws SQLException {
        String sql = "DELETE FROM reserva WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idReserva);
            stmt.executeUpdate();
        }
    }

    public void eliminarHuesped(int huespedId) throws SQLException {
        String contarReservasSql = "SELECT COUNT(*) FROM reserva WHERE huesped_id = ?";
        String eliminarSql = "DELETE FROM huesped WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement countStmt = conn.prepareStatement(contarReservasSql)) {
                countStmt.setInt(1, huespedId);
                try (ResultSet rs = countStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("El huésped tiene reservas registradas. Elimina primero sus reservas.");
                    }
                }
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(eliminarSql)) {
                deleteStmt.setInt(1, huespedId);
                deleteStmt.executeUpdate();
            }
        }
    }
}