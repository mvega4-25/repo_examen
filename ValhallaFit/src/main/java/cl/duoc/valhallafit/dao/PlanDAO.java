package cl.duoc.valhallafit.dao;

import cl.duoc.valhallafit.model.Plan;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de los planes (patrón DAO).
 * Si una operación no puede completarse, lanza PersistenciaException con un mensaje
 * que indica qué operación falló.
 */
public interface PlanDAO {

    /** @return todos los planes, cada uno como PlanLibre o PlanClases, con su socio. */
    List<Plan> obtenerTodos() throws PersistenciaException;

    /** @return el plan con ese código, o vacío si no existe. */
    Optional<Plan> buscarPorCodigo(String codigo) throws PersistenciaException;

    /** Guarda un plan nuevo con todos sus datos, incluidos los propios de su tipo. */
    void insertar(Plan plan) throws PersistenciaException;

    /** Modifica el plan que tiene el mismo código. El código y el tipo no cambian. */
    void actualizar(Plan plan) throws PersistenciaException;

    /** Elimina el plan con el código indicado. */
    void eliminar(String codigo) throws PersistenciaException;

    /** @return cantidad de planes que tiene un socio (regla R2). */
    int contarPorSocio(String rutSocio) throws PersistenciaException;

    /** @return cantidad de planes de un tipo que no están finalizados (regla R3). */
    int contarNoFinalizadosPorTipo(String tipo) throws PersistenciaException;
}
