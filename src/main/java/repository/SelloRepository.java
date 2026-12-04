package repository;

import dao.CompradorDAO;
import dao.OrdenSelloDAO;
import exception.LimiteActivoException;
import exception.PersistenciaException;
import exception.ValidacionException;
import model.*;

import java.util.List;
import java.util.Optional;

public class SelloRepository {
    private static final int LIMITE_MANUALES_ACTIVOS = 10;
    private static final int LIMITE_AUTOMATICOS_ACTIVOS = 8;

    private final OrdenSelloDAO ordenDAO;
    private final CompradorDAO compradorDAO;

    // Recibe los DAO por sus interfaces (cumple requisito de arquitectura)
    public SelloRepository(OrdenSelloDAO ordenDAO, CompradorDAO compradorDAO) {
        this.ordenDAO = ordenDAO;
        this.compradorDAO = compradorDAO;
    }

    public List<OrdenSello> listarOrdenes() throws PersistenciaException {
        return ordenDAO.listarTodas();
    }

    public List<Comprador> listarCompradores() throws PersistenciaException {
        return compradorDAO.listarTodos();
    }

    // Sobrecarga de método 1: buscar por código
    public Optional<OrdenSello> buscar(String codigo) throws PersistenciaException {
        return ordenDAO.buscarPorCodigo(codigo);
    }

    // Sobrecarga de método 2: buscar todas las órdenes de un comprador
    public List<OrdenSello> buscar(Comprador comprador) throws PersistenciaException {
        return ordenDAO.listarTodas().stream()
                .filter(o -> o.getComprador().equals(comprador))
                .toList();
    }

    public void registrarComprador(Comprador comprador) throws ValidacionException, PersistenciaException {
        if (compradorDAO.buscarPorCodigo(comprador.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe un comprador con el código " + comprador.getCodigo());
        }
        compradorDAO.guardar(comprador);
    }

    public void registrarOrden(OrdenSello orden)
            throws ValidacionException, LimiteActivoException, PersistenciaException {

        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe una solicitud con el código " + orden.getCodigo());
        }

        // Si el comprador es nuevo, lo guardamos primero
        if (compradorDAO.buscarPorCodigo(orden.getComprador().getCodigo()).isEmpty()) {
            compradorDAO.guardar(orden.getComprador());
        }

        // Variante R3: validar límite de solicitudes activas
        if (orden.getEstado() != EstadoOrden.FINALIZADA) {
            validarLimiteActivo(orden);
        }

        ordenDAO.guardar(orden);
    }

    public void actualizarOrden(OrdenSello ordenActualizada)
            throws ValidacionException, LimiteActivoException, PersistenciaException {

        OrdenSello anterior = ordenDAO.buscarPorCodigo(ordenActualizada.getCodigo())
                .orElseThrow(() -> new ValidacionException("No existe la solicitud " + ordenActualizada.getCodigo()));

        if (compradorDAO.buscarPorCodigo(ordenActualizada.getComprador().getCodigo()).isEmpty()) {
            compradorDAO.guardar(ordenActualizada.getComprador());
        }

        // Variante R3: si antes era finalizada o cambió de tipo y ahora queda activa, validar límite
        boolean nuevaEsActiva = ordenActualizada.getEstado() != EstadoOrden.FINALIZADA;
        boolean anteriorEraActiva = anterior.getEstado() != EstadoOrden.FINALIZADA;
        boolean cambioTipo = !anterior.getClass().equals(ordenActualizada.getClass());

        if (nuevaEsActiva && (!anteriorEraActiva || cambioTipo)) {
            validarLimiteActivo(ordenActualizada);
        }

        ordenDAO.actualizar(ordenActualizada);
    }

    public void eliminarOrden(String codigo) throws PersistenciaException {
        ordenDAO.eliminar(codigo);
    }

    private void validarLimiteActivo(OrdenSello orden) throws LimiteActivoException, PersistenciaException {
        if (orden instanceof SelloManual) {
            int activos = ordenDAO.contarActivasPorTipo("MANUAL");
            if (activos >= LIMITE_MANUALES_ACTIVOS) {
                throw new LimiteActivoException(
                        "Límite alcanzado (R3): ya existen " + LIMITE_MANUALES_ACTIVOS + " solicitudes activas de Sello Manual.");
            }
        } else if (orden instanceof SelloAutomatico) {
            int activos = ordenDAO.contarActivasPorTipo("AUTOMATICO");
            if (activos >= LIMITE_AUTOMATICOS_ACTIVOS) {
                throw new LimiteActivoException(
                        "Límite alcanzado (R3): ya existen " + LIMITE_AUTOMATICOS_ACTIVOS + " solicitudes activas de Sello Automático.");
            }
        }
    }
}
