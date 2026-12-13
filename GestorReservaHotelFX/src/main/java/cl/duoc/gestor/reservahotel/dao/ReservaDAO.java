package cl.duoc.gestor.reservahotel.dao;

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

public class ReservaDAO {

    public List<Reserva> listarTodas() throws SQLException {
        String sql = """
                SELECT r.id, r.nro_habitacion, r.noches, r.tarifa_noche, r.tipo,
                       h.id AS huesped_id, h.rut, h.nombre, h.telefono
                FROM reserva r
                INNER JOIN huesped h ON r.huesped_id = h.id
                ORDER BY r.id DESC
                """;

        List<Reserva> reservas = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservas.add(mapearReserva(rs));
            }
        } catch (ReservaInvalidaException e) {
            throw new SQLException("Datos corruptos o inválidos en la tabla reserva: " + e.getMessage(), e);
        }
        return reservas;
    }

    public Reserva insertar(Reserva reserva) throws SQLException {
        String sql = """
                INSERT INTO reserva (nro_habitacion, noches, tarifa_noche, tipo, huesped_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, reserva.getNroHabitacion());
            ps.setInt(2, reserva.getNoches());
            ps.setInt(3, reserva.getTarifaNoche());
            ps.setString(4, reserva.getTipo());
            ps.setInt(5, reserva.getHuesped().getId());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    reserva.setId(keys.getInt(1));
                }
            }
        }
        return reserva;
    }

    public boolean actualizar(Reserva reserva) throws SQLException {
        String sql = """
                UPDATE reserva
                SET nro_habitacion = ?, noches = ?, tarifa_noche = ?, tipo = ?, huesped_id = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reserva.getNroHabitacion());
            ps.setInt(2, reserva.getNoches());
            ps.setInt(3, reserva.getTarifaNoche());
            ps.setString(4, reserva.getTipo());
            ps.setInt(5, reserva.getHuesped().getId());
            ps.setInt(6, reserva.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM reserva WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException, ReservaInvalidaException {
        Huesped huesped = new Huesped(
                rs.getInt("huesped_id"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );

        int id = rs.getInt("id");
        String nroHabitacion = rs.getString("nro_habitacion");
        int noches = rs.getInt("noches");
        int tarifaNoche = rs.getInt("tarifa_noche");
        String tipo = rs.getString("tipo");

        if ("SUITE".equalsIgnoreCase(tipo)) {
            return new ReservaSuite(id, nroHabitacion, noches, tarifaNoche, huesped);
        }
        return new ReservaEstandar(id, nroHabitacion, noches, tarifaNoche, huesped);
    }
}