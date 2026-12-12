package cl.duoc.valhallafit.model;

import java.time.LocalDate;

/**
 * Contrato común de los planes que se pueden renovar (C3).
 * Lo implementan PlanLibre y PlanClases.
 */
public interface Renovable {

    /** @return fecha en que termina el plan (inicio + duración). */
    LocalDate getFechaTermino();

    /**
     * Extiende la duración del plan.
     *
     * @param meses meses a agregar (mayor que cero); la duración total no puede superar 12 meses.
     */
    void renovar(int meses);
}
