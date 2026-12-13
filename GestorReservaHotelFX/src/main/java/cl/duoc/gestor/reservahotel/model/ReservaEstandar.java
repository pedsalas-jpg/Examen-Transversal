package cl.duoc.gestor.reservahotel.model;

import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;

public class ReservaEstandar extends Reserva {

    public ReservaEstandar() {
    }

    public ReservaEstandar(int id, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        super(id, nroHabitacion, noches, tarifaNoche, huesped);
    }

    public ReservaEstandar(String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        super(nroHabitacion, noches, tarifaNoche, huesped);
    }

    @Override
    public String getTipo() {
        return "ESTANDAR";
    }

    @Override
    public int calcularTotal() {
        return getNoches() * getTarifaNoche();
    }
}
