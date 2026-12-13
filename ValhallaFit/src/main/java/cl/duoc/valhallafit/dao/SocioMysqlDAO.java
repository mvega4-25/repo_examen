package cl.duoc.valhallafit.dao;

import cl.duoc.valhallafit.conexion.ConexionVF;
import cl.duoc.valhallafit.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del DAO de socios sobre MySQL.
 * Todas las sentencias son parametrizadas y todos los recursos se cierran con un try-with-resources.
 */
public class SocioMysqlDAO implements SocioDAO {

    private static final String SQL_OBTENER_TODOS =
            "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";

    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException {
        List<Socio> socios = new ArrayList<>();
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                socios.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de socios: " + e.getMessage(), e);
        }
        return socios;
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar al socio " + rut + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar al socio " + socio.getRut() + ": no se insertó ninguna fila.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar al socio " + socio.getRut() + ": " + e.getMessage(), e);
        }
    }

    private Socio mapear(ResultSet rs) throws SQLException {
        return new Socio(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
    }
}
