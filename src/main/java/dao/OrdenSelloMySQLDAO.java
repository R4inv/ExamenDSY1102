package dao;

import database.ConexionMySQL;
import exception.PersistenciaException;
import exception.ValidacionException;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenSelloMySQLDAO implements OrdenSelloDAO {

    private static final String SELECT_BASE = """
            SELECT o.codigo, o.tipo, o.descripcion, o.cantidad, o.estado,
                   c.codigo AS comp_codigo, c.nombre AS comp_nombre, c.correo AS comp_correo,
                   m.caracteres, m.material,
                   a.tamano, a.tinta
            FROM orden_sello o
            INNER JOIN comprador c ON o.codigo_comprador = c.codigo
            LEFT JOIN sello_manual m ON o.codigo = m.codigo_orden
            LEFT JOIN sello_automatico a ON o.codigo = a.codigo_orden
            """;

    @Override
    public List<OrdenSello> listarTodas() throws PersistenciaException {
        List<OrdenSello> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY o.codigo";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar las solicitudes: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<OrdenSello> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + " WHERE o.codigo = ?";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(OrdenSello orden) throws PersistenciaException {
        String sqlOrden = "INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad, estado, codigo_comprador) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionMySQL.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlOrden)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, (orden instanceof SelloManual) ? "MANUAL" : "AUTOMATICO");
                    ps.setString(3, orden.getDescripcion());
                    ps.setInt(4, orden.getCantidad());
                    ps.setString(5, orden.getEstado().getEtiqueta());
                    ps.setString(6, orden.getComprador().getCodigo());

                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No se insertó la solicitud principal.");
                    }
                }

                insertarDetalle(conn, orden);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(OrdenSello orden) throws PersistenciaException {
        String sqlOrden = "UPDATE orden_sello SET tipo = ?, descripcion = ?, cantidad = ?, estado = ?, codigo_comprador = ? WHERE codigo = ?";
        String delManual = "DELETE FROM sello_manual WHERE codigo_orden = ?";
        String delAuto = "DELETE FROM sello_automatico WHERE codigo_orden = ?";

        try (Connection conn = ConexionMySQL.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlOrden)) {
                    ps.setString(1, (orden instanceof SelloManual) ? "MANUAL" : "AUTOMATICO");
                    ps.setString(2, orden.getDescripcion());
                    ps.setInt(3, orden.getCantidad());
                    ps.setString(4, orden.getEstado().getEtiqueta());
                    ps.setString(5, orden.getComprador().getCodigo());
                    ps.setString(6, orden.getCodigo());

                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No se encontró la solicitud para actualizar.");
                    }
                }

                // Limpiamos detalles previos por si cambió de Manual a Automático o viceversa
                try (PreparedStatement ps1 = conn.prepareStatement(delManual);
                     PreparedStatement ps2 = conn.prepareStatement(delAuto)) {
                    ps1.setString(1, orden.getCodigo());
                    ps1.executeUpdate();
                    ps2.setString(1, orden.getCodigo());
                    ps2.executeUpdate();
                }

                insertarDetalle(conn, orden);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        // ON DELETE CASCADE en MySQL elimina automáticamente el registro en sello_manual o sello_automatico
        String sql = "DELETE FROM orden_sello WHERE codigo = ?";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la solicitud para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipoBD) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_sello WHERE tipo = ? AND estado <> 'Finalizada'";

        try (Connection conn = ConexionMySQL.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoBD);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar solicitudes activas: " + e.getMessage(), e);
        }
    }

    private void insertarDetalle(Connection conn, OrdenSello orden) throws SQLException, PersistenciaException {
        if (orden instanceof SelloManual manual) {
            String sql = "INSERT INTO sello_manual (codigo_orden, caracteres, material) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, manual.getCodigo());
                ps.setInt(2, manual.getCaracteres());
                ps.setString(3, manual.getMaterial());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el detalle del sello manual.");
                }
            }
        } else if (orden instanceof SelloAutomatico auto) {
            String sql = "INSERT INTO sello_automatico (codigo_orden, tamano, tinta) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, auto.getCodigo());
                ps.setString(2, auto.getTamano());
                ps.setString(3, auto.getTinta());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el detalle del sello automático.");
                }
            }
        }
    }

    private OrdenSello mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Comprador comprador = new Comprador(
                rs.getString("comp_codigo"),
                rs.getString("comp_nombre"),
                rs.getString("comp_correo")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad");
        EstadoOrden estado = EstadoOrden.fromTexto(rs.getString("estado"));

        if ("MANUAL".equalsIgnoreCase(tipo)) {
            return new SelloManual(
                    codigo, descripcion, cantidad, estado, comprador,
                    rs.getInt("caracteres"), rs.getString("material")
            );
        } else {
            return new SelloAutomatico(
                    codigo, descripcion, cantidad, estado, comprador,
                    rs.getString("tamano"), rs.getString("tinta")
            );
        }
    }
}
