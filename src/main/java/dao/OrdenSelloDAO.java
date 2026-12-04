package dao;

import exception.PersistenciaException;
import model.OrdenSello;
import java.util.List;
import java.util.Optional;

public interface OrdenSelloDAO {
    List<OrdenSello> listarTodas() throws PersistenciaException;
    Optional<OrdenSello> buscarPorCodigo(String codigo) throws PersistenciaException;
    void guardar(OrdenSello orden) throws PersistenciaException;
    void actualizar(OrdenSello orden) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    int contarActivasPorTipo(String tipoBD) throws PersistenciaException;
}