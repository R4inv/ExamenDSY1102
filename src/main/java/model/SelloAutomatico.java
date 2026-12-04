package model;

import exception.ValidacionException;

public class SelloAutomatico extends OrdenSello {
    private String tamano; // "pequeño" o "grande"
    private String tinta;  // "negra" o "color"

    public SelloAutomatico(String codigo, String descripcion, int cantidad, EstadoOrden estado,
                           Comprador comprador, String tamano, String tinta) throws ValidacionException {
        super(codigo, descripcion, cantidad, estado, comprador);
        setTamano(tamano);
        setTinta(tinta);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) throws ValidacionException {
        if (tamano == null) {
            throw new ValidacionException("El tamaño es obligatorio.");
        }
        String normalizado = tamano.trim().toLowerCase();
        if (!normalizado.equals("pequeño") && !normalizado.equals("pequeno") && !normalizado.equals("grande")) {
            throw new ValidacionException("El tamaño debe ser 'pequeño' o 'grande'.");
        }
        this.tamano = normalizado.equals("grande") ? "grande" : "pequeño";
    }

    public String getTinta() {
        return tinta;
    }

    public void setTinta(String tinta) throws ValidacionException {
        if (tinta == null) {
            throw new ValidacionException("El tipo de tinta es obligatorio.");
        }
        String normalizado = tinta.trim().toLowerCase();
        if (!normalizado.equals("negra") && !normalizado.equals("color")) {
            throw new ValidacionException("La tinta debe ser 'negra' o 'color'.");
        }
        this.tinta = normalizado;
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = tamano.equals("pequeño") ? 2000 : 3500;
        int recargoTinta = tinta.equals("color") ? 500 : 0;
        return getCantidad() * (tarifaTamano + recargoTinta);
    }

    @Override
    public String getTipo() {
        return "Automático";
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s | Sello Automático (%s, tinta %s) | %d u. | %s | $%,d",
                getCodigo(), tamano, tinta, getCantidad(), getComprador().getNombre(), calcularValor());
    }
}