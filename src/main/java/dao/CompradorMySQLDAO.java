package dao;

import database.ConexionMySQL;
import exception.PersistenciaException;
import exception.ValidacionException;
import model.Comprador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompradorMySQLDAO implements CompradorDAO {

    @Override
    public List<Comprador> listarTodos() throws PersistenciaException {
        List<Comprador> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM comprador ORDER BY codigo";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Comprador(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar los compradores: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Comprador> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM comprador WHERE codigo = ?";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Comprador(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(Comprador comprador) throws PersistenciaException {
        String sql = "INSERT INTO comprador (codigo, nombre, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, comprador.getCodigo());
            ps.setString(2, comprador.getNombre());
            ps.setString(3, comprador.getCorreo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el comprador.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el comprador: " + e.getMessage(), e);
        }
    }
}