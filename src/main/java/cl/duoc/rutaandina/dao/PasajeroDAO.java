package cl.duoc.rutaandina.dao;

import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.model.Pasajero;

import java.util.List;

public interface PasajeroDAO {

    List<Pasajero> obtenerTodos() throws DataException;

    void insertar(Pasajero pasajero) throws DataException;

    void actualizar(Pasajero pasajero) throws DataException;

    void eliminar(String rut) throws DataException;
}