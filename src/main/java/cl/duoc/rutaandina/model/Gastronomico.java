package cl.duoc.rutaandina.model;

import java.time.LocalDate;

public class Gastronomico extends Reserva implements IncluyeTraslado {

    public static final String TIPO = "Gastronómico";

    private static final double PRECIO_POR_PERSONA = 18000;
    private static final double PRECIO_DEGUSTACION = 3000;
    private static final double RECARGO_VINO_POR_PERSONA = 7000;
    private static final double TRASLADO_POR_PERSONA = 4000;

    private int degustaciones;
    private boolean incluyeVino;

    public Gastronomico(String codigo, String nombre, LocalDate fecha, int cantidadPersonas, Pasajero pasajero,
                        int degustaciones, boolean incluyeVino) {
        super(codigo, nombre, fecha, cantidadPersonas, pasajero);
        setDegustaciones(degustaciones);
        this.incluyeVino = incluyeVino;
    }

    public int getDegustaciones() {
        return degustaciones;
    }

    public void setDegustaciones(int degustaciones) {
        if (degustaciones < 3 || degustaciones > 10) {
            throw new IllegalArgumentException("El número de degustaciones debe estar entre 3 y 10.");
        }
        this.degustaciones = degustaciones;
    }

    public boolean isIncluyeVino() {
        return incluyeVino;
    }

    public void setIncluyeVino(boolean incluyeVino) {
        this.incluyeVino = incluyeVino;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTraslado() {
        return TRASLADO_POR_PERSONA * getCantidadPersonas();
    }

    @Override
    public double calcularPrecioTotal() {
        double precio = PRECIO_POR_PERSONA * getCantidadPersonas() + PRECIO_DEGUSTACION * degustaciones;
        if (incluyeVino) {
            precio += RECARGO_VINO_POR_PERSONA * getCantidadPersonas();
        }
        return precio + calcularCostoTraslado();
    }
}