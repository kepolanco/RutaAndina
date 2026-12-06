package cl.duoc.rutaandina.model;

public class Pasajero {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Pasajero(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("\\d{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos, con guion).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del pasajero es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            throw new IllegalArgumentException("El correo no tiene un formato válido (ejemplo: nombre@correo.cl).");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Pasajero p && rut.equals(p.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

}
