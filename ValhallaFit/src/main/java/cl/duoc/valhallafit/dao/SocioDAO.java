package cl.duoc.valhallafit.dao;

import cl.duoc.valhallafit.model.Socio;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de los socios (patrón DAO).
 */
public interface SocioDAO {

    /** @return todos los socios registrados, ordenados por nombre. */
    List<Socio> obtenerTodos() throws PersistenciaException;

    /** @return el socio con ese RUT, o vacío si no existe. */
    Optional<Socio> buscarPorRut(String rut) throws PersistenciaException;

    /** Guarda un socio nuevo. */
    void insertar(Socio socio) throws PersistenciaException;
}
