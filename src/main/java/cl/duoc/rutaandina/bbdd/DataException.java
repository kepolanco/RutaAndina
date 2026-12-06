package cl.duoc.rutaandina.bbdd;

public class DataException extends Exception {

    public DataException(String mensaje) {
        super(mensaje);
    }

    public DataException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}