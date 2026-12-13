package cl.duoc.gestor.reservahotel.repository;

import cl.duoc.gestor.reservahotel.dao.HuespedDAO;
import cl.duoc.gestor.reservahotel.dao.ReservaDAO;
import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;
import cl.duoc.gestor.reservahotel.model.Huesped;
import cl.duoc.gestor.reservahotel.model.Reserva;
import cl.duoc.gestor.reservahotel.model.ReservaEstandar;
import cl.duoc.gestor.reservahotel.model.ReservaSuite;

import java.sql.SQLException;
import java.util.List;

public class ReservaRepository {

    private final HuespedDAO huespedDAO;
    private final ReservaDAO reservaDAO;

    public ReservaRepository() {
        this.huespedDAO = new HuespedDAO();
        this.reservaDAO = new ReservaDAO();
    }

    public ReservaRepository(HuespedDAO huespedDAO, ReservaDAO reservaDAO) {
        this.huespedDAO = huespedDAO;
        this.reservaDAO = reservaDAO;
    }

    public List<Huesped> obtenerHuespedes() throws SQLException {
        return huespedDAO.listarTodos();
    }

    public Huesped registrarHuesped(String rut, String nombre, String telefono)
            throws ReservaInvalidaException, SQLException {
        if (rut == null || rut.isBlank() || nombre == null || nombre.isBlank() || telefono == null || telefono.isBlank()) {
            throw new ReservaInvalidaException("RUT, nombre y teléfono del huésped son obligatorios.");
        }
        Huesped huesped = new Huesped(rut, nombre, telefono);
        return huespedDAO.insertar(huesped);
    }

    public List<Reserva> listarReservas() throws SQLException {
        return reservaDAO.listarTodas();
    }

    public Reserva crearReserva(String tipo, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException, SQLException {
        Reserva reserva = construirReserva(0, tipo, nroHabitacion, noches, tarifaNoche, huesped);
        return reservaDAO.insertar(reserva);
    }

    public boolean actualizarReserva(int id, String tipo, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException, SQLException {
        if (id <= 0) {
            throw new ReservaInvalidaException("Debes seleccionar una reserva válida para editar.");
        }
        Reserva reserva = construirReserva(id, tipo, nroHabitacion, noches, tarifaNoche, huesped);
        return reservaDAO.actualizar(reserva);
    }

    public boolean eliminarReserva(int id) throws ReservaInvalidaException, SQLException {
        if (id <= 0) {
            throw new ReservaInvalidaException("Debes seleccionar una reserva válida para eliminar.");
        }
        return reservaDAO.eliminar(id);
    }

    private Reserva construirReserva(int id, String tipo, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        if (tipo == null) {
            throw new ReservaInvalidaException("Debes indicar el tipo de habitación (ESTANDAR o SUITE).");
        }
        return switch (tipo.trim().toUpperCase()) {
            case "ESTANDAR" -> new ReservaEstandar(id, nroHabitacion, noches, tarifaNoche, huesped);
            case "SUITE" -> new ReservaSuite(id, nroHabitacion, noches, tarifaNoche, huesped);
            default -> throw new ReservaInvalidaException("Tipo de reserva no válido: " + tipo);
        };
    }
}