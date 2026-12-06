package cl.duoc.rutaandina.model;

import java.time.LocalDate;

public abstract class Reserva {

    private String codigo;
    private String nombre;
    private LocalDate fecha;
    private int cantidadPersonas;
    private Pasajero pasajero;
    private EstadoReserva estado;

    protected Reserva(String codigo, String nombre, LocalDate fecha, int cantidadPersonas, Pasajero pasajero) {
        setCodigo(codigo);
        setNombre(nombre);
        setFecha(fecha);
        setCantidadPersonas(cantidadPersonas);
        setPasajero(pasajero);
        this.estado = EstadoReserva.RESERVADA;
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("R\\d{3}")) {
            throw new IllegalArgumentException("El código debe ser una R seguida de 3 dígitos (ejemplo: R001).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new IllegalArgumentException("El nombre de la reserva debe tener entre 3 y 60 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Seleccione la fecha de la reserva.");
        }
        this.fecha = fecha;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        if (cantidadPersonas < 1 || cantidadPersonas > 15) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 15.");
        }
        this.cantidadPersonas = cantidadPersonas;
    }

    public Pasajero getPasajero() {
        return pasajero;
    }

    public void setPasajero(Pasajero pasajero) {
        if (pasajero == null) {
            throw new IllegalArgumentException("Seleccione el pasajero de la reserva.");
        }
        this.pasajero = pasajero;
    }

    public String getNombrePasajero() {
        return pasajero.getNombreCompleto();
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        this.estado = estado;
    }

    /** La fecha de la reserva debe ser la fecha actual o una fecha futura. */
    public static void validarFechaNoPasada(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Seleccione la fecha de la reserva.");
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la reserva debe ser hoy o una fecha futura.");
        }
    }


    public abstract String getTipo();

    public abstract double calcularPrecioTotal();

    public boolean esEditable() {
        return !estado.esUltimo();
    }

    public void avanzarEstado() {
        estado = estado.siguiente();
    }
}