package cl.duoc.rutaandina.dao;

import cl.duoc.rutaandina.bbdd.ConexionBD;
import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.model.Pasajero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class PasajeroDAOImpl implements PasajeroDAO {

    @Override
    public List<Pasajero> obtenerTodos() throws DataException {
        List<Pasajero> pasajeros = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM pasajero ORDER BY nombre_completo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pasajeros.add(new Pasajero(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new DataException("No fue posible listar los pasajeros desde la base de datos.", e);
        }
        return pasajeros;
    }

    @Override
    public void insertar(Pasajero pasajero) throws DataException {
        String sql = "INSERT INTO pasajero (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pasajero.getRut());
            ps.setString(2, pasajero.getNombreCompleto());
            ps.setString(3, pasajero.getTelefono());
            ps.setString(4, pasajero.getCorreo());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // La clave primaria (rut) ya existe
            throw new DataException("Ya existe un pasajero con el RUT " + pasajero.getRut() + ".", e);
        } catch (SQLException e) {
            throw new DataException("No fue posible registrar el pasajero en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Pasajero pasajero) throws DataException {
        String sql = "UPDATE pasajero SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pasajero.getNombreCompleto());
            ps.setString(2, pasajero.getTelefono());
            ps.setString(3, pasajero.getCorreo());
            ps.setString(4, pasajero.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("No fue posible actualizar el pasajero en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws DataException {
        String sql = "DELETE FROM pasajero WHERE rut = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // La clave foránea de reserva impide eliminarlo
            throw new DataException("No se puede eliminar el pasajero porque tiene reservas asociadas.", e);
        } catch (SQLException e) {
            throw new DataException("No fue posible eliminar el pasajero de la base de datos.", e);
        }
    }
}