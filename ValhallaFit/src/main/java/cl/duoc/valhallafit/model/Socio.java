package cl.duoc.valhallafit.model;


/**
 * Socio del gimnasio (C4). Un socio puede tener varios planes; cada plan pertenece a un solo socio.
 * Todos los datos son ficticios.
 */
public class Socio {

    private static final int LARGO_TELEFONO = 9;
    private static final int LARGO_MAXIMO_NOMBRE = 80;

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    /** Acepta el RUT con o sin puntos; lo guarda sin puntos y con la K en mayúscula. */
    public final void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.trim().toUpperCase().replace(".", "");
        String mensajeFormato = "El RUT debe tener el formato 12345678-5 (con guion y dígito verificador).";
        int largo = limpio.length();
        if (largo < 9 || largo > 10) {
            throw new IllegalArgumentException(mensajeFormato);
        }
        if (limpio.indexOf("-") != largo - 2) {
            throw new IllegalArgumentException(mensajeFormato);
        }
        String cuerpo = limpio.substring(0, largo - 2);
        String digito = limpio.substring(largo - 1);
        if (!numeroValido(cuerpo, 7, 8)) {
            throw new IllegalArgumentException(mensajeFormato);
        }
        if (!digito.equals("K") && !numeroValido(digito, 1, 1)) {
            throw new IllegalArgumentException("El dígito verificador del RUT debe ser un número del 0 al 9 o la letra K.");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public final void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        String limpio = nombreCompleto.trim();
        if (limpio.length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre completo no puede tener más de " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        String limpio = telefono.trim();
        if (!numeroValido(limpio, LARGO_TELEFONO, LARGO_TELEFONO)) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = limpio;
    }

    /** @return true si el texto es un número entero sin signo con entre minimo y maximo dígitos. */
    private static boolean numeroValido(String texto, int minimo, int maximo) {
        if (texto.length() < minimo || texto.length() > maximo) {
            return false;
        }
        if (texto.startsWith("+") || texto.startsWith("-")) {
            return false;
        }
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
