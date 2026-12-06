package cl.duoc.rutaandina.model;

import java.time.LocalDate;
import java.util.List;

public class Trekking extends Reserva implements IncluyeTraslado {

    public static final String TIPO = "Trekking";
    public static final List<String> DIFICULTADES = List.of("Baja", "Media", "Alta");

    private static final double PRECIO_POR_PERSONA = 25000;
    private static final double RECARGO_MEDIA = 8000;
    private static final double RECARGO_ALTA = 15000;
    private static final double TRASLADO_POR_PERSONA = 7000;

    private String dificultad;
    private double distanciaKm;

    // constructor
    public Trekking(String codigo, String nombre, LocalDate fecha, int cantidadPersonas, Pasajero pasajero,
                    String dificultad, double distanciaKm) {
        super(codigo, nombre, fecha, cantidadPersonas, pasajero);
        setDificultad(dificultad);
        setDistanciaKm(distanciaKm);
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        if (dificultad == null || !DIFICULTADES.contains(dificultad)) {
            throw new IllegalArgumentException("La dificultad debe ser Baja, Media o Alta.");
        }
        this.dificultad = dificultad;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        if (distanciaKm < 3 || distanciaKm > 30) {
            throw new IllegalArgumentException("La distancia debe estar entre 3 y 30 km.");
        }
        this.distanciaKm = distanciaKm;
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
        double precioPorPersona = PRECIO_POR_PERSONA;
        if (dificultad.equals("Media")) {
            precioPorPersona += RECARGO_MEDIA;
        } else if (dificultad.equals("Alta")) {
            precioPorPersona += RECARGO_ALTA;
        }
        return precioPorPersona * getCantidadPersonas() + calcularCostoTraslado();
    }
}