package cl.duoc.rutaandina.dao;

import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.model.Reserva;

import java.util.List;

public interface ReservaDAO {

    List<Reserva> obtenerTodos() throws DataException;

    void insertar(Reserva reserva) throws DataException;

    void actualizar(Reserva reserva) throws DataException;

    void eliminar(String codigo) throws DataException;
}