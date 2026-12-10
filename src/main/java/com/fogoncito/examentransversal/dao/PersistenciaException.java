package com.fogoncito.examentransversal.dao;

/**
 * misma exception que se uso para la prueba 3
 * basicamente copie el codigo de la exception.
 */

public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }


}
