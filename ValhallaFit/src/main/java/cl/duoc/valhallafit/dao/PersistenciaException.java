package cl.duoc.valhallafit.dao;

/**
 * Error de almacenamiento (el mensaje indica qué operación no pudo completarse
 * y se muestra en el área de mensajes de la ventana)
 */
public class PersistenciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
