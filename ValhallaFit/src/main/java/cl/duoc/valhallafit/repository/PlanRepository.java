package cl.duoc.valhallafit.repository;

import cl.duoc.valhallafit.dao.PersistenciaException;
import cl.duoc.valhallafit.dao.PlanDAO;
import cl.duoc.valhallafit.dao.SocioDAO;
import cl.duoc.valhallafit.model.Plan;
import cl.duoc.valhallafit.model.Renovable;
import cl.duoc.valhallafit.model.Socio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository: centraliza las operaciones sobre planes y socios (patrón DAO/Repository).
 * <p>
 * Los controladores solo hablan con esta clase. Aquí viven las reglas de negocio
 * que necesitan consultar la base de datos (código repetido, límite por socio y
 * capacidad por tipo). Los DAO se reciben por el constructor como interfaces,
 * así el Repository no sabe si el almacenamiento es MySQL u otro.
 */
public class PlanRepository {

    /** Regla R2: máximo de planes por socio. */
    public static final int MAXIMO_PLANES_POR_SOCIO = 3;

    private final PlanDAO planDAO;
    private final SocioDAO socioDAO;

    /** Planes leídos desde la base de datos en la última carga. */
    private final List<Plan> planes = new ArrayList<>();

    public PlanRepository(PlanDAO planDAO, SocioDAO socioDAO) {
        this.planDAO = planDAO;
        this.socioDAO = socioDAO;
    }

    // ------------------------------------------------------------ lectura

    /** Vuelve a leer todos los planes desde la base de datos. */
    public void cargar() throws PersistenciaException {
        List<Plan> leidos = planDAO.obtenerTodos();
        planes.clear();
        planes.addAll(leidos);
    }

    /** @return copia de los planes de la última carga. */
    public List<Plan> listarPlanes() {
        return new ArrayList<>(planes);
    }

    /** @return todos los socios registrados. */
    public List<Socio> listarSocios() throws PersistenciaException {
        return socioDAO.obtenerTodos();
    }

    // ------------------------------------------------------------ escritura

    /**
     * Registra un plan nuevo. Si su socio no existe, lo registra en ese momento.
     *
     * @throws IllegalArgumentException si la fecha de inicio es anterior a hoy o muy lejana
     * @throws IllegalArgumentException si el código ya existe, si el socio ya tiene el máximo de planes
     *                               o si el tipo no tiene cupos
     */
    public void registrarPlan(Plan plan) throws PersistenciaException {
        if (plan == null) {
            throw new IllegalArgumentException("No hay datos del plan para registrar.");
        }
        Plan.validarFechaInicioNueva(plan.getFechaInicio(), LocalDate.now());
        if (planDAO.buscarPorCodigo(plan.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un plan con el código " + plan.getCodigo() + ". Usa otro código.");
        }
        validarLimiteDelSocio(plan.getSocio());
        validarCapacidadDelTipo(plan);
        asegurarSocioRegistrado(plan.getSocio());
        planDAO.insertar(plan);
    }

    /**
     * Guarda los cambios de un plan existente (el código no cambia).
     *
     * @throws IllegalArgumentException si el plan no existe o si cambia a un socio que ya tiene el máximo de planes
     */
    public void actualizarPlan(Plan plan) throws PersistenciaException {
        Plan actual = obtenerExistente(plan.getCodigo());
        if (!actual.getFechaInicio().equals(plan.getFechaInicio())) {
            // Solo se exige la regla si la fecha cambió: un plan ya iniciado conserva su fecha.
            Plan.validarFechaInicioNueva(plan.getFechaInicio(), LocalDate.now());
        }
        boolean cambiaDeSocio = !actual.getSocio().getRut().equals(plan.getSocio().getRut());
        if (cambiaDeSocio) {
            validarLimiteDelSocio(plan.getSocio());
        }
        asegurarSocioRegistrado(plan.getSocio());
        planDAO.actualizar(plan);
    }

    public void eliminarPlan(String codigo) throws PersistenciaException {
        planDAO.eliminar(codigo);
    }

    /**
     * Pasa el plan al estado siguiente.
     *
     * @return el nuevo estado
     * @throws IllegalArgumentException si el plan ya está en el último estado
     */
    public String avanzarEstado(String codigo) throws PersistenciaException {
        Plan plan = obtenerExistente(codigo);
        plan.avanzarEstado();
        planDAO.actualizar(plan);
        return plan.getEstado();
    }

    /**
     * Renueva el plan por la cantidad de meses indicada (usa el contrato Renovable).
     *
     * @return la nueva duración total en meses
     * @throws IllegalArgumentException si los meses no son mayores que cero
     * @throws IllegalArgumentException si la duración total superaría 12 meses
     */
    public int renovarPlan(String codigo, int meses) throws PersistenciaException {
        Plan plan = obtenerExistente(codigo);
        if (!(plan instanceof Renovable renovable)) {
            throw new IllegalArgumentException("El plan " + codigo + " no se puede renovar.");
        }
        renovable.renovar(meses);
        planDAO.actualizar(plan);
        return plan.getDuracionMeses();
    }

    // ------------------------------------------------------------ reglas y apoyo

    /** Regla R2: un socio puede tener como máximo MAXIMO_PLANES_POR_SOCIO planes. */
    private void validarLimiteDelSocio(Socio socio) throws PersistenciaException {
        int actuales = planDAO.contarPorSocio(socio.getRut());
        if (actuales >= MAXIMO_PLANES_POR_SOCIO) {
            throw new IllegalArgumentException("El socio " + socio.getNombreCompleto() + " ya tiene " + actuales
                    + " planes y el máximo permitido es " + MAXIMO_PLANES_POR_SOCIO + ".");
        }
    }

    /** Regla R3: cada tipo admite un máximo de planes sin finalizar (no cuenta los finalizados). */
    private void validarCapacidadDelTipo(Plan plan) throws PersistenciaException {
        int vigentes = planDAO.contarNoFinalizadosPorTipo(plan.getTipo());
        int maximo = plan.getCapacidadMaxima();
        if (vigentes >= maximo) {
            throw new IllegalArgumentException("No hay cupos para " + plan.getTipo() + ": ya hay " + vigentes
                    + " planes sin finalizar y el máximo es " + maximo + ".");
        }
    }

    private void asegurarSocioRegistrado(Socio socio) throws PersistenciaException {
        if (socioDAO.buscarPorRut(socio.getRut()).isEmpty()) {
            socioDAO.insertar(socio);
        }
    }

    private Plan obtenerExistente(String codigo) throws PersistenciaException {
        return planDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("El plan " + codigo + " no existe."));
    }
}
