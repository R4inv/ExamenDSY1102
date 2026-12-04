package model;

import exception.ValidacionException;
import java.util.Objects;

public class Comprador {
    private static final String PATRON_CODIGO = "^ENT-\\d{4}$";
    private static final String PATRON_CORREO = "^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    private final String codigo;
    private String nombre;
    private String correo;

    public Comprador(String codigo, String nombre, String correo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches(PATRON_CODIGO)) {
            throw new ValidacionException("El código del comprador debe tener el formato ENT-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del comprador es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches(PATRON_CORREO)) {
            throw new ValidacionException("El correo del comprador no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Comprador that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}