package cl.duoc.rutaandina.dao;

import cl.duoc.rutaandina.bbdd.ConexionBD;
import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.model.EstadoReserva;
import cl.duoc.rutaandina.model.Gastronomico;
import cl.duoc.rutaandina.model.Pasajero;
import cl.duoc.rutaandina.model.Reserva;
import cl.duoc.rutaandina.model.Trekking;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    private static final int TIPO_TREKKING = 1;
    private static final int TIPO_GASTRONOMICO = 2;

    @Override
    public List<Reserva> obtenerTodos() throws DataException {
        List<Reserva> reservas = new ArrayList<>();
        String sql = "SELECT r.codigo, r.id_tipo, r.nombre, r.fecha, r.cantidad_personas, r.estado, " +
                "r.dificultad, r.distancia_km, r.degustaciones, r.incluye_vino, " +
                "p.rut, p.nombre_completo, p.telefono, p.correo " +
                "FROM reserva r JOIN pasajero p ON r.rut_pasajero = p.rut " +
                "ORDER BY r.codigo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pasajero pasajero = new Pasajero(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );
                Reserva reserva;
                // Según id_tipo se construye el objeto de la clase que corresponde
                if (rs.getInt("id_tipo") == TIPO_TREKKING) {
                    reserva = new Trekking(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getDate("fecha").toLocalDate(),
                            rs.getInt("cantidad_personas"),
                            pasajero,
                            rs.getString("dificultad"),
                            rs.getDouble("distancia_km")
                    );
                } else {
                    reserva = new Gastronomico(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getDate("fecha").toLocalDate(),
                            rs.getInt("cantidad_personas"),
                            pasajero,
                            rs.getInt("degustaciones"),
                            rs.getBoolean("incluye_vino")
                    );
                }
                reserva.setEstado(EstadoReserva.valueOf(rs.getString("estado")));
                reservas.add(reserva);
            }
        } catch (SQLException e) {
            throw new DataException("No fue posible listar las reservas desde la base de datos.", e);
        }
        return reservas;
    }

    @Override
    public void insertar(Reserva reserva) throws DataException {
        String sql = "INSERT INTO reserva (codigo, id_tipo, nombre, fecha, cantidad_personas, rut_pasajero, " +
                "dificultad, distancia_km, degustaciones, incluye_vino) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, reserva.getCodigo());
            ps.setInt(2, obtenerIdTipo(reserva));
            ps.setString(3, reserva.getNombre());
            ps.setDate(4, Date.valueOf(reserva.getFecha()));
            ps.setInt(5, reserva.getCantidadPersonas());
            ps.setString(6, reserva.getPasajero().getRut());
            asignarDatosDelTipo(ps, 7, reserva);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataException("Ya existe una reserva con el código " + reserva.getCodigo() + ".", e);
        } catch (SQLException e) {
            throw new DataException("No fue posible registrar la reserva en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws DataException {
        String sql = "UPDATE reserva SET nombre = ?, fecha = ?, cantidad_personas = ?, rut_pasajero = ?, " +
                "dificultad = ?, distancia_km = ?, degustaciones = ?, incluye_vino = ?, estado = ? " +
                "WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, reserva.getNombre());
            ps.setDate(2, Date.valueOf(reserva.getFecha()));
            ps.setInt(3, reserva.getCantidadPersonas());
            ps.setString(4, reserva.getPasajero().getRut());
            asignarDatosDelTipo(ps, 5, reserva);
            ps.setString(9, reserva.getEstado().name());
            ps.setString(10, reserva.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("No fue posible actualizar la reserva en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws DataException {
        String sql = "DELETE FROM reserva WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("No fue posible eliminar la reserva de la base de datos.", e);
        }
    }

    private void asignarDatosDelTipo(PreparedStatement ps, int posicion, Reserva reserva) throws SQLException {
        if (reserva instanceof Trekking trekking) {
            ps.setString(posicion, trekking.getDificultad());
            ps.setDouble(posicion + 1, trekking.getDistanciaKm());
            ps.setNull(posicion + 2, Types.INTEGER);
            ps.setNull(posicion + 3, Types.BOOLEAN);
        } else if (reserva instanceof Gastronomico gastronomico) {
            ps.setNull(posicion, Types.VARCHAR);
            ps.setNull(posicion + 1, Types.DECIMAL);
            ps.setInt(posicion + 2, gastronomico.getDegustaciones());
            ps.setBoolean(posicion + 3, gastronomico.isIncluyeVino());
        }
    }

    private int obtenerIdTipo(Reserva reserva) {
        if (reserva instanceof Trekking) {
            return TIPO_TREKKING;
        }
        return TIPO_GASTRONOMICO;
    }
}