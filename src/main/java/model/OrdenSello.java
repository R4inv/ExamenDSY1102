package model;

import exception.ValidacionException;
import java.util.Objects;

public abstract class OrdenSello implements Resumible {
    private static final String PATRON_CODIGO = "^SEL-\\d{4}$";

    private final String codigo;
    private String descripcion;
    private int cantidad;
    private EstadoOrden estado;
    private Comprador comprador;

    public OrdenSello(String codigo, String descripcion, int cantidad, EstadoOrden estado, Comprador comprador)
            throws ValidacionException {
        if (codigo == null || !codigo.trim().matches(PATRON_CODIGO)) {
            throw new ValidacionException("El código de la orden debe tener el formato SEL-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
        setDescripcion(descripcion);
        setCantidad(cantidad);
        this.estado = (estado == null) ? EstadoOrden.PENDIENTE : estado;
        setComprador(comprador);
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidacionException {
        if (cantidad < 1 || cantidad > 100) {
            throw new ValidacionException("La cantidad debe estar entre 1 y 100 unidades.");
        }
        this.cantidad = cantidad;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) throws ValidacionException {
        if (comprador == null) {
            throw new ValidacionException("Debe asignar un comprador a la solicitud.");
        }
        this.comprador = comprador;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrdenSello that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
