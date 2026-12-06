package cl.duoc.rutaandina.model;

public enum EstadoReserva {

    RESERVADA("Reservada"),
    PAGADA("Pagada"),
    EN_CURSO("En curso"),
    REALIZADA("Realizada");

    private final String descripcion;

    EstadoReserva(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean esUltimo() {
        return this == REALIZADA;
    }

    public EstadoReserva siguiente() {
        if (esUltimo()) {
            throw new IllegalArgumentException("La reserva ya está Realizada: no tiene un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return descripcion;
    }
}