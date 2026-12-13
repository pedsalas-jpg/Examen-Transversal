package cl.duoc.gestor.reservahotel.model;

import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;

public class ReservaSuite extends Reserva {

    public static final int RECARGO_NOCHE_SUITE = 15000;

    public ReservaSuite() {
    }

    public ReservaSuite(int id, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        super(id, nroHabitacion, noches, tarifaNoche, huesped);
    }

    public ReservaSuite(String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        super(nroHabitacion, noches, tarifaNoche, huesped);
    }

    @Override
    public String getTipo() {
        return "SUITE";
    }

    @Override
    public int calcularTotal() {
        return getNoches() * (getTarifaNoche() + RECARGO_NOCHE_SUITE);
    }
}