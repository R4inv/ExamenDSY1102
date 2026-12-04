package model;

import exception.ValidacionException;

public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoOrden fromTexto(String texto) throws ValidacionException {
        if (texto == null) {
            throw new ValidacionException("El estado no puede estar vacío.");
        }
        for (EstadoOrden estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto.trim()) || estado.name().equalsIgnoreCase(texto.trim())) {
                return estado;
            }
        }
        throw new ValidacionException("Estado no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
