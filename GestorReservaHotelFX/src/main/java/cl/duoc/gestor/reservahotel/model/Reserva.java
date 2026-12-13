package cl.duoc.gestor.reservahotel.model;

import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;

public abstract class Reserva implements Facturable {

    private int id;
    private String nroHabitacion;
    private int noches;
    private int tarifaNoche;
    private Huesped huesped;

    protected Reserva() {
    }

    protected Reserva(int id, String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        validarDatos(nroHabitacion, noches, tarifaNoche, huesped);
        this.id = id;
        this.nroHabitacion = nroHabitacion.trim();
        this.noches = noches;
        this.tarifaNoche = tarifaNoche;
        this.huesped = huesped;
    }

    protected Reserva(String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        validarDatos(nroHabitacion, noches, tarifaNoche, huesped);
        this.nroHabitacion = nroHabitacion.trim();
        this.noches = noches;
        this.tarifaNoche = tarifaNoche;
        this.huesped = huesped;
    }

    private void validarDatos(String nroHabitacion, int noches, int tarifaNoche, Huesped huesped)
            throws ReservaInvalidaException {
        if (nroHabitacion == null || nroHabitacion.isBlank()) {
            throw new ReservaInvalidaException("El número de habitación es obligatorio.");
        }
        if (noches <= 0) {
            throw new ReservaInvalidaException("La cantidad de noches debe ser mayor a 0.");
        }
        if (tarifaNoche <= 0) {
            throw new ReservaInvalidaException("La tarifa por noche debe ser mayor a 0.");
        }
        if (huesped == null) {
            throw new ReservaInvalidaException("Debe asociar un huésped a la reserva.");
        }
    }

    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNroHabitacion() {
        return nroHabitacion;
    }

    public void setNroHabitacion(String nroHabitacion) throws ReservaInvalidaException {
        if (nroHabitacion == null || nroHabitacion.isBlank()) {
            throw new ReservaInvalidaException("El número de habitación es obligatorio.");
        }
        this.nroHabitacion = nroHabitacion.trim();
    }

    public int getNoches() {
        return noches;
    }

    public void setNoches(int noches) throws ReservaInvalidaException {
        if (noches <= 0) {
            throw new ReservaInvalidaException("La cantidad de noches debe ser mayor a 0.");
        }
        this.noches = noches;
    }

    public int getTarifaNoche() {
        return tarifaNoche;
    }

    public void setTarifaNoche(int tarifaNoche) throws ReservaInvalidaException {
        if (tarifaNoche <= 0) {
            throw new ReservaInvalidaException("La tarifa por noche debe ser mayor a 0.");
        }
        this.tarifaNoche = tarifaNoche;
    }

    public Huesped getHuesped() {
        return huesped;
    }

    public void setHuesped(Huesped huesped) throws ReservaInvalidaException {
        if (huesped == null) {
            throw new ReservaInvalidaException("Debe asociar un huésped a la reserva.");
        }
        this.huesped = huesped;
    }
}
