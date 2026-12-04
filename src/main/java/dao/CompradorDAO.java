package dao;

import exception.PersistenciaException;
import model.Comprador;
import java.util.List;
import java.util.Optional;

public interface CompradorDAO {
    List<Comprador> listarTodos() throws PersistenciaException;
    Optional<Comprador> buscarPorCodigo(String codigo) throws PersistenciaException;
    void guardar(Comprador comprador) throws PersistenciaException;
}
