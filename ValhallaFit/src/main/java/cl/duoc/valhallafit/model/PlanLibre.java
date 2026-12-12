package cl.duoc.valhallafit.model;


import java.time.LocalDate;

/**
 * Plan Libre: acceso a la sala de máquinas.
 * <p>
 * Datos propios: horario (Mañana, Tarde o Todo el día) y días por semana (1 a 7).
 * Valor mensual: depende del horario elegido
 * (Mañana $25.000, Tarde $28.000, Todo el día $35.000).
 */
public class PlanLibre extends Plan implements Renovable {

    public static final String TIPO = "Plan Libre";
    public static final String PREFIJO = "PL";
    public static final int CAPACIDAD_MAXIMA = 40;

    public static final String MANANA = "Mañana";
    public static final String TARDE = "Tarde";
    public static final String TODO_EL_DIA = "Todo el día";
    public static final String[] HORARIOS = {MANANA, TARDE, TODO_EL_DIA};

    private static final double VALOR_MANANA = 25000;
    private static final double VALOR_TARDE = 28000;
    private static final double VALOR_TODO_EL_DIA = 35000;
    private static final int DIAS_MINIMO = 1;
    private static final int DIAS_MAXIMO = 7;

    private String horario;
    private int diasPorSemana;

    public PlanLibre(String codigo, LocalDate fechaInicio, int duracionMeses, Socio socio,
                     String horario, int diasPorSemana) {
        super(PREFIJO, codigo, fechaInicio, duracionMeses, socio);
        setHorario(horario);
        setDiasPorSemana(diasPorSemana);
    }

    public String getHorario() {
        return horario;
    }

    public final void setHorario(String horario) {
        if (horario == null || horario.isBlank()) {
            throw new IllegalArgumentException("Selecciona el horario del plan.");
        }
        if (!horario.equals(MANANA) && !horario.equals(TARDE) && !horario.equals(TODO_EL_DIA)) {
            throw new IllegalArgumentException("El horario \"" + horario + "\" no existe.");
        }
        this.horario = horario;
    }

    public int getDiasPorSemana() {
        return diasPorSemana;
    }

    public final void setDiasPorSemana(int diasPorSemana) {
        if (diasPorSemana < DIAS_MINIMO || diasPorSemana > DIAS_MAXIMO) {
            throw new IllegalArgumentException("Los días por semana deben estar entre " + DIAS_MINIMO + " y " + DIAS_MAXIMO + ".");
        }
        this.diasPorSemana = diasPorSemana;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorMensual() {
        if (horario.equals(MANANA)) {
            return VALOR_MANANA;
        }
        if (horario.equals(TARDE)) {
            return VALOR_TARDE;
        }
        return VALOR_TODO_EL_DIA;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public void renovar(int meses) {
        extenderDuracion(meses);
    }
}
