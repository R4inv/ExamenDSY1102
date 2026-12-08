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

    public Optional<OrdenSello> buscar(String codigo) throws PersistenciaException {
        return ordenDAO.buscarPorCodigo(codigo);
    }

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
    // El booleano indica si el usuario marcó "Registrar comprador nuevo" en el formulario
    public void registrarOrden(OrdenSello orden, boolean compradorNuevo)
            throws ValidacionException, LimiteActivoException, PersistenciaException {
        // 1. Validar que el código de la orden no esté repetido
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe una solicitud con el código " + orden.getCodigo());
        }

        // 2. Validar el límite de solicitudes activas si la orden no está finalizada (R3)
        if (orden.getEstado() != EstadoOrden.FINALIZADA) {
            validarLimiteActivo(orden);
        }

        // 3. Validar el comprador (nuevo o existente)
        validarComprador(orden.getComprador(), compradorNuevo);

        // 4. Recién ahora se escribe en la base de datos
        if (compradorNuevo) {
            compradorDAO.guardar(orden.getComprador());
        }
        ordenDAO.guardar(orden);
    }

    public void actualizarOrden(OrdenSello ordenActualizada, boolean compradorNuevo)
            throws ValidacionException, LimiteActivoException, PersistenciaException {

        OrdenSello anterior = ordenDAO.buscarPorCodigo(ordenActualizada.getCodigo())
                .orElseThrow(() -> new ValidacionException("No existe la solicitud " + ordenActualizada.getCodigo()));

        // 1. Validar R3: solo si la orden pasa a ocupar un cupo que antes no ocupaba
        boolean nuevaEsActiva = ordenActualizada.getEstado() != EstadoOrden.FINALIZADA;
        boolean anteriorEraActiva = anterior.getEstado() != EstadoOrden.FINALIZADA;
        boolean cambioTipo = !anterior.getClass().equals(ordenActualizada.getClass());

        if (nuevaEsActiva && (!anteriorEraActiva || cambioTipo)) {
            validarLimiteActivo(ordenActualizada);
        }

        // 2. Validar el comprador (nuevo o existente)
        validarComprador(ordenActualizada.getComprador(), compradorNuevo);

        // 3. Recién ahora se escribe en la base de datos
        if (compradorNuevo) {
            compradorDAO.guardar(ordenActualizada.getComprador());
        }
        ordenDAO.actualizar(ordenActualizada);
    }

    // Comprador nuevo: su código no debe existir. Comprador existente: su código debe existir.
    // No escribe nada en la base; solo valida.
    private void validarComprador(Comprador comprador, boolean compradorNuevo)
            throws ValidacionException, PersistenciaException {
        String codigoComprador = comprador.getCodigo();
        boolean existe = compradorDAO.buscarPorCodigo(codigoComprador).isPresent();
        if (compradorNuevo && existe) {
            throw new ValidacionException("Ya existe un comprador con el código " + codigoComprador
                    + ". Selecciónelo en la lista de compradores existentes.");
        }
        if (!compradorNuevo && !existe) {
            throw new ValidacionException("El comprador " + codigoComprador + " no existe.");
        }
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
