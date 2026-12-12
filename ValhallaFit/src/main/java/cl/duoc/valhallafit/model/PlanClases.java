package cl.duoc.valhallafit.model;


import java.time.LocalDate;

/**
 * Plan Clases: clases grupales.
 * <p>
 * Datos propios: disciplina (Spinning, Yoga o Zumba) y clases por semana (1 a 7).
 * Valor mensual: $15.000 más $5.000 por cada clase semanal.
 */
public class PlanClases extends Plan implements Renovable {

    public static final String TIPO = "Plan Clases";
    public static final String PREFIJO = "PC";
    public static final int CAPACIDAD_MAXIMA = 20;

    public static final String SPINNING = "Spinning";
    public static final String YOGA = "Yoga";
    public static final String ZUMBA = "Zumba";
    public static final String[] DISCIPLINAS = {SPINNING, YOGA, ZUMBA};

    private static final double VALOR_BASE = 15000;
    private static final double VALOR_POR_CLASE = 5000;
    private static final int CLASES_MINIMO = 1;
    private static final int CLASES_MAXIMO = 7;

    private String disciplina;
    private int clasesPorSemana;

    public PlanClases(String codigo, LocalDate fechaInicio, int duracionMeses, Socio socio,
                      String disciplina, int clasesPorSemana) {
        super(PREFIJO, codigo, fechaInicio, duracionMeses, socio);
        setDisciplina(disciplina);
        setClasesPorSemana(clasesPorSemana);
    }

    public String getDisciplina() {
        return disciplina;
    }

    public final void setDisciplina(String disciplina) {
        if (disciplina == null || disciplina.isBlank()) {
            throw new IllegalArgumentException("Selecciona la disciplina del plan.");
        }
        if (!disciplina.equals(SPINNING) && !disciplina.equals(YOGA) && !disciplina.equals(ZUMBA)) {
            throw new IllegalArgumentException("La disciplina \"" + disciplina + "\" no existe.");
        }
        this.disciplina = disciplina;
    }

    public int getClasesPorSemana() {
        return clasesPorSemana;
    }

    public final void setClasesPorSemana(int clasesPorSemana) {
        if (clasesPorSemana < CLASES_MINIMO || clasesPorSemana > CLASES_MAXIMO) {
            throw new IllegalArgumentException("Las clases por semana deben estar entre " + CLASES_MINIMO + " y " + CLASES_MAXIMO + ".");
        }
        this.clasesPorSemana = clasesPorSemana;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorMensual() {
        return VALOR_BASE + VALOR_POR_CLASE * clasesPorSemana;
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
