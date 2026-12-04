package model;

import exception.ValidacionException;

public class SelloManual extends OrdenSello {
    private int caracteres;
    private String material; // "goma" o "polímero"

    public SelloManual(String codigo, String descripcion, int cantidad, EstadoOrden estado,
                       Comprador comprador, int caracteres, String material) throws ValidacionException {
        super(codigo, descripcion, cantidad, estado, comprador);
        setCaracteres(caracteres);
        setMaterial(material);
    }

    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) throws ValidacionException {
        if (caracteres < 1 || caracteres > 500) {
            throw new ValidacionException("Los caracteres deben estar entre 1 y 500.");
        }
        this.caracteres = caracteres;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("El material es obligatorio.");
        }
        String normalizado = material.trim().toLowerCase();
        if (!normalizado.equals("goma") && !normalizado.equals("polímero") && !normalizado.equals("polimero")) {
            throw new ValidacionException("El material debe ser 'goma' o 'polímero'.");
        }
        this.material = normalizado.equals("goma") ? "goma" : "polímero";
    }

    @Override
    public int calcularValor() {
        int tarifa = material.equals("goma") ? 50 : 150;
        return getCantidad() * caracteres * tarifa;
    }

    @Override
    public String getTipo() {
        return "Manual";
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s | Sello Manual (%s, %d chars) | %d u. | %s | $%,d",
                getCodigo(), material, caracteres, getCantidad(), getComprador().getNombre(), calcularValor());
    }
}