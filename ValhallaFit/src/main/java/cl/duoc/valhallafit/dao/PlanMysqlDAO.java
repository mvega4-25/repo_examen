package cl.duoc.valhallafit.dao;

import cl.duoc.valhallafit.conexion.ConexionVF;
import cl.duoc.valhallafit.model.Plan;
import cl.duoc.valhallafit.model.PlanClases;
import cl.duoc.valhallafit.model.PlanLibre;
import cl.duoc.valhallafit.model.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del DAO de planes sobre MySQL.
 * <ul>
 *   <li>Todas las sentencias son parametrizadas (un ? por cada valor).</li>
 *   <li>La conexión y los demás recursos se cierran con try-with-resources, incluso si hay error.</li>
 *   <li>Si la base de datos falla, se lanza PersistenciaException indicando la operación.</li>
 *   <li>En las escrituras se verifica la cantidad de filas afectadas.</li>
 * </ul>
 */
public class PlanMysqlDAO implements PlanDAO {

    // Identificadores de la tabla tipo_plan
    private static final int ID_TIPO_LIBRE = 1;
    private static final int ID_TIPO_CLASES = 2;

    private static final String SQL_OBTENER_TODOS =
            "SELECT p.codigo, p.id_tipo, p.fecha_inicio, p.duracion_meses, p.id_estado, "
            + "p.horario, p.dias_por_semana, p.disciplina, p.clases_por_semana, "
            + "s.rut, s.nombre_completo, s.telefono "
            + "FROM plan_contratado p INNER JOIN socio s ON p.rut_socio = s.rut "
            + "ORDER BY p.codigo";

    private static final String SQL_BUSCAR_POR_CODIGO =
            "SELECT p.codigo, p.id_tipo, p.fecha_inicio, p.duracion_meses, p.id_estado, "
            + "p.horario, p.dias_por_semana, p.disciplina, p.clases_por_semana, "
            + "s.rut, s.nombre_completo, s.telefono "
            + "FROM plan_contratado p INNER JOIN socio s ON p.rut_socio = s.rut "
            + "WHERE p.codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO plan_contratado (codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, id_estado, "
            + "horario, dias_por_semana, disciplina, clases_por_semana) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE plan_contratado SET rut_socio = ?, fecha_inicio = ?, duracion_meses = ?, id_estado = ?, "
            + "horario = ?, dias_por_semana = ?, disciplina = ?, clases_por_semana = ? "
            + "WHERE codigo = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM plan_contratado WHERE codigo = ?";

    private static final String SQL_CONTAR_POR_SOCIO =
            "SELECT COUNT(*) FROM plan_contratado WHERE rut_socio = ?";

    private static final String SQL_CONTAR_NO_FINALIZADOS_POR_TIPO =
            "SELECT COUNT(*) FROM plan_contratado p INNER JOIN tipo_plan t ON p.id_tipo = t.id_tipo "
            + "WHERE t.descripcion = ? AND p.id_estado <> ?";

    // ------------------------------------------------------------ consultas

    @Override
    public List<Plan> obtenerTodos() throws PersistenciaException {
        List<Plan> planes = new ArrayList<>();
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                planes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de planes: " + e.getMessage(), e);
        }
        return planes;
    }

    @Override
    public Optional<Plan> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el plan " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorSocio(String rutSocio) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_POR_SOCIO)) {
            ps.setString(1, rutSocio);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los planes del socio " + rutSocio + ": " + e.getMessage(), e);
        }
    }

    @Override
    public int contarNoFinalizadosPorTipo(String tipo) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_NO_FINALIZADOS_POR_TIPO)) {
            ps.setString(1, tipo);
            ps.setInt(2, Plan.idDeEstado(Plan.FINALIZADO));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los planes sin finalizar de tipo " + tipo + ": " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------ escrituras

    @Override
    public void insertar(Plan plan) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, plan.getCodigo());
            ps.setInt(2, plan instanceof PlanLibre ? ID_TIPO_LIBRE : ID_TIPO_CLASES);
            ps.setString(3, plan.getSocio().getRut());
            ps.setDate(4, Date.valueOf(plan.getFechaInicio()));
            ps.setInt(5, plan.getDuracionMeses());
            ps.setInt(6, Plan.idDeEstado(plan.getEstado()));
            asignarDatosPropios(ps, plan, 7);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el plan " + plan.getCodigo() + ": no se insertó ninguna fila.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el plan " + plan.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Plan plan) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, plan.getSocio().getRut());
            ps.setDate(2, Date.valueOf(plan.getFechaInicio()));
            ps.setInt(3, plan.getDuracionMeses());
            ps.setInt(4, Plan.idDeEstado(plan.getEstado()));
            asignarDatosPropios(ps, plan, 5);
            ps.setString(9, plan.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo actualizar el plan " + plan.getCodigo() + ": el plan no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el plan " + plan.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionVF.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar el plan " + codigo + ": el plan no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el plan " + codigo + ": " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------ apoyo

    /**
     * Asigna los cuatro parámetros de los datos propios de cada tipo, en este orden:
     * horario, días por semana, disciplina y clases por semana.
     * Los que no corresponden al tipo se guardan como NULL.
     *
     * @param primerIndice posición del parámetro del horario en la sentencia
     */
    private void asignarDatosPropios(PreparedStatement ps, Plan plan, int primerIndice) throws SQLException {
        if (plan instanceof PlanLibre libre) {
            ps.setString(primerIndice, libre.getHorario());
            ps.setInt(primerIndice + 1, libre.getDiasPorSemana());
            ps.setNull(primerIndice + 2, Types.VARCHAR);
            ps.setNull(primerIndice + 3, Types.INTEGER);
        } else if (plan instanceof PlanClases clases) {
            ps.setNull(primerIndice, Types.VARCHAR);
            ps.setNull(primerIndice + 1, Types.INTEGER);
            ps.setString(primerIndice + 2, clases.getDisciplina());
            ps.setInt(primerIndice + 3, clases.getClasesPorSemana());
        }
    }

    /** Convierte la fila actual en un objeto PlanLibre o PlanClases, según su tipo. */
    private Plan mapear(ResultSet rs) throws SQLException {
        Socio socio = new Socio(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        LocalDate fechaInicio = rs.getDate("fecha_inicio").toLocalDate();
        int duracionMeses = rs.getInt("duracion_meses");

        Plan plan;
        if (rs.getInt("id_tipo") == ID_TIPO_LIBRE) {
            plan = new PlanLibre(codigo, fechaInicio, duracionMeses, socio,
                    rs.getString("horario"), rs.getInt("dias_por_semana"));
        } else {
            plan = new PlanClases(codigo, fechaInicio, duracionMeses, socio,
                    rs.getString("disciplina"), rs.getInt("clases_por_semana"));
        }
        plan.setEstado(Plan.estadoDeId(rs.getInt("id_estado")));
        return plan;
    }
}
