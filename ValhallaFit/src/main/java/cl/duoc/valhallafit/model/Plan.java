package cl.duoc.valhallafit.model;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Plan contratado por un socio (elemento principal del negocio, C1).
 * <p>
 * Datos comunes: código, fecha de inicio, duración en meses, estado y socio.
 * Cada tipo de plan (PlanLibre, PlanClases) agrega sus datos propios y calcula
 * el valor mensual con su propia regla (C2, polimorfismo).
 * <p>
 * El código (C5) se valida al crear el plan y no tiene método set: no se puede modificar.
 */
public abstract class Plan {

    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 12;
    public static final int DIAS_MAXIMOS_ANTICIPACION = 30;

    // Estados posibles de un plan, en orden (el id en la base de datos es la posición + 1)
    public static final String PENDIENTE_DE_PAGO = "Pendiente de pago";
    public static final String ACTIVO = "Activo";
    public static final String FINALIZADO = "Finalizado";
    public static final String[] ESTADOS = {PENDIENTE_DE_PAGO, ACTIVO, FINALIZADO};

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String codigo;
    private LocalDate fechaInicio;
    private int duracionMeses;
    private String estado;
    private Socio socio;

    /**
     * @param prefijo letras del tipo de plan que debe tener el código (PL o PC)
     */
    protected Plan(String prefijo, String codigo, LocalDate fechaInicio, int duracionMeses, Socio socio) {
        this.codigo = validarCodigo(prefijo, codigo);
        setFechaInicio(fechaInicio);
        setDuracionMeses(duracionMeses);
        setSocio(socio);
        this.estado = PENDIENTE_DE_PAGO;
    }

    /** Revisa el formato XX-0000: dos caracteres, un guion y cuatro dígitos. */
    private static boolean formatoCodigoValido(String codigo) {
        if (codigo.length() != 7 || codigo.indexOf("-") != 2) {
            return false;
        }
        String numero = codigo.substring(3);
        if (numero.startsWith("+") || numero.startsWith("-")) {
            return false;
        }
        try {
            Integer.parseInt(numero);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String validarCodigo(String prefijo, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!formatoCodigoValido(limpio)) {
            throw new IllegalArgumentException("El código debe tener el formato XX-0000 (dos letras, un guion y cuatro dígitos), por ejemplo "
                    + prefijo + "-0001.");
        }
        if (!limpio.startsWith(prefijo + "-")) {
            throw new IllegalArgumentException("El código de este tipo de plan debe comenzar con " + prefijo
                    + "-, por ejemplo " + prefijo + "-0001.");
        }
        return limpio;
    }

    /**
     * Regla para la fecha de inicio de un plan que se registra (o cuya fecha se cambia):
     * no puede ser anterior a hoy ni más de DIAS_MAXIMOS_ANTICIPACION días después de hoy.
     * No se aplica al leer planes desde la base de datos, que pueden haber comenzado hace tiempo.
     *
     * @param hoy fecha de referencia (se recibe como parámetro para poder probar la regla)
     * @throws IllegalArgumentException si la fecha está vacía o fuera del rango permitido
     */
    public static void validarFechaInicioNueva(LocalDate fecha, LocalDate hoy) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de inicio no puede estar vacía.");
        }
        if (fecha.isBefore(hoy)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser anterior a hoy ("
                    + hoy.format(FORMATO_FECHA) + ").");
        }
        LocalDate maxima = hoy.plusDays(DIAS_MAXIMOS_ANTICIPACION);
        if (fecha.isAfter(maxima)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser más de " + DIAS_MAXIMOS_ANTICIPACION
                    + " días después de hoy (fecha máxima: " + maxima.format(FORMATO_FECHA) + ").");
        }
    }

    private static void validarDuracion(int meses) {
        if (meses < DURACION_MINIMA || meses > DURACION_MAXIMA) {
            throw new IllegalArgumentException("La duración debe estar entre " + DURACION_MINIMA + " y "
                    + DURACION_MAXIMA + " meses.");
        }
    }

    // ------------------------------------------------------------ datos comunes

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public final void setFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio no puede estar vacía.");
        }
        this.fechaInicio = fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public final void setDuracionMeses(int duracionMeses) {
        validarDuracion(duracionMeses);
        this.duracionMeses = duracionMeses;
    }

    public String getEstado() {
        return estado;
    }

    public final void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        if (posicionEstado(estado) == -1) {
            throw new IllegalArgumentException("El estado \"" + estado + "\" no existe.");
        }
        this.estado = estado;
    }

    /** @return posición del estado en ESTADOS, o -1 si no existe. */
    private static int posicionEstado(String estado) {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                return i;
            }
        }
        return -1;
    }

    /** @return identificador del estado en la base de datos (1, 2 o 3). */
    public static int idDeEstado(String estado) {
        int posicion = posicionEstado(estado);
        if (posicion == -1) {
            throw new IllegalArgumentException("El estado \"" + estado + "\" no existe.");
        }
        return posicion + 1;
    }

    /** @return nombre del estado que tiene ese identificador en la base de datos. */
    public static String estadoDeId(int id) {
        if (id < 1 || id > ESTADOS.length) {
            throw new IllegalArgumentException("No existe un estado con el identificador " + id + ".");
        }
        return ESTADOS[id - 1];
    }

    public Socio getSocio() {
        return socio;
    }

    public final void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("El plan debe estar asociado a un socio.");
        }
        this.socio = socio;
    }

    // ------------------------------------------------------------ comportamiento

    /** Pasa el plan al estado siguiente (Pendiente de pago, Activo, Finalizado). */
    public void avanzarEstado() {
        int posicion = posicionEstado(estado);
        if (posicion == ESTADOS.length - 1) {
            throw new IllegalArgumentException("El plan ya está en el último estado (" + estado + ").");
        }
        this.estado = ESTADOS[posicion + 1];
    }

    /** @return fecha en que termina el plan (inicio + duración). */
    public LocalDate getFechaTermino() {
        return fechaInicio.plusMonths(duracionMeses);
    }

    /**
     * Suma meses a la duración (usado por renovar en los tipos que implementan Renovable).
     *
     * @throws IllegalArgumentException  si los meses no son mayores que cero
     * @throws IllegalArgumentException si la duración total superaría el máximo
     */
    protected void extenderDuracion(int meses) {
        if (meses <= 0) {
            throw new IllegalArgumentException("Los meses a renovar deben ser mayores que cero.");
        }
        int maximoRenovable = DURACION_MAXIMA - duracionMeses;
        if (meses > maximoRenovable) {
            throw new IllegalArgumentException("La duración total no puede superar " + DURACION_MAXIMA
                    + " meses. Este plan dura " + duracionMeses + " y puede renovarse como máximo por "
                    + maximoRenovable + " meses más.");
        }
        this.duracionMeses += meses;
    }

    // ------------------------------------------------------------ polimorfismo

    /** @return nombre del tipo de plan ("Plan Libre" o "Plan Clases"). */
    public abstract String getTipo();

    /** @return valor de un mes del plan, según la regla de cada tipo (C2). */
    public abstract double calcularValorMensual();

    /** @return cantidad máxima de planes sin finalizar que admite este tipo (regla R3). */
    public abstract int getCapacidadMaxima();

    /** @return valor total del plan: valor mensual por la duración en meses. */
    public double calcularValorTotal() {
        return calcularValorMensual() * duracionMeses;
    }

    /**
     * Sobrecarga: valor total que tendría el plan si durara la cantidad de meses indicada.
     *
     * @throws IllegalArgumentException si los meses están fuera de rango (1 a 12)
     */
    public double calcularValorTotal(int meses) {
        validarDuracion(meses);
        return calcularValorMensual() * meses;
    }

    @Override
    public String toString() {
        return codigo + " (" + getTipo() + ")";
    }
}
