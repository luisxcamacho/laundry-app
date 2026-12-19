package com.laundry.dao;

import com.laundry.model.Cliente;
import com.laundry.model.DetalleNota;
import com.laundry.model.Nota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class NotaDAO {

    /**
     * Guarda cliente + nota + detalles en una sola transacción atómica.
     * Retorna el id interno generado para la nota.
     */
    public int guardarNotaCompleta(Cliente cliente, Nota nota) throws SQLException {
        String sqlCliente = "INSERT INTO cliente (nombre, telefono, direccion, colonia) VALUES (?, ?, ?, ?);";
        String sqlNota = "INSERT INTO nota (folio, cliente_id, fecha_recepcion, fecha_entrega_prometida, "
                + "estado, total, a_cuenta, resta, atendio, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
        String sqlDetalle = "INSERT INTO detalle_nota (nota_id, concepto, cantidad, precio_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?);";

        Connection conn = null;
        try {
            conn = ConexionSQLite.conectar();
            conn.setAutoCommit(false);

            // 1. Insertar cliente
            int clienteId;
            try (PreparedStatement ps = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, cliente.getNombre().trim());
                ps.setString(2, vacioANull(cliente.getTelefono()));
                ps.setString(3, vacioANull(cliente.getDireccion()));
                ps.setString(4, vacioANull(cliente.getColonia()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo obtener el id del cliente.");
                    }
                    clienteId = keys.getInt(1);
                }
            }

            // 2. Insertar nota
            int notaId;
            try (PreparedStatement ps = conn.prepareStatement(sqlNota, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nota.getFolio().trim().toUpperCase());
                ps.setInt(2, clienteId);
                ps.setString(3, nota.getFechaRecepcion());
                ps.setString(4, nota.getFechaEntregaPrometida());
                ps.setString(5, "PENDIENTE");
                ps.setDouble(6, nota.getTotal());
                ps.setDouble(7, nota.getACuenta());
                ps.setDouble(8, nota.getResta());
                ps.setString(9, vacioANull(nota.getAtendio()));
                ps.setString(10, vacioANull(nota.getObservaciones()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo obtener el id de la nota.");
                    }
                    notaId = keys.getInt(1);
                }
            }

            // 3. Insertar renglones (detalle_nota)
            try (PreparedStatement ps = conn.prepareStatement(sqlDetalle)) {
                for (DetalleNota d : nota.getDetalles()) {
                    ps.setInt(1, notaId);
                    ps.setString(2, d.getConcepto().trim());
                    ps.setDouble(3, d.getCantidad());
                    ps.setDouble(4, d.getPrecioUnitario());
                    ps.setDouble(5, d.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            nota.setId(notaId);
            return notaId;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Busca notas por folio o nombre de cliente. Si filtro está vacío, lista las últimas 50.
     */
    public List<Nota> buscarNotas(String filtro, boolean soloPendientes) throws SQLException {
        List<Nota> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT n.id, n.folio, n.cliente_id, c.nombre AS nombre_cliente, ")
                .append("n.fecha_recepcion, n.fecha_entrega_prometida, n.fecha_entrega_real, ")
                .append("n.estado, n.total, n.a_cuenta, n.resta, n.atendio, n.observaciones ")
                .append("FROM nota n INNER JOIN cliente c ON c.id = n.cliente_id ")
                .append("WHERE 1=1 ");

        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();
        if (tieneFiltro) {
            sql.append("AND (UPPER(n.folio) LIKE ? OR UPPER(c.nombre) LIKE ?) ");
        }
        if (soloPendientes) {
            sql.append("AND n.estado = 'PENDIENTE' ");
        }
        sql.append("ORDER BY n.id DESC LIMIT 50;");

        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (tieneFiltro) {
                String patron = "%" + filtro.trim().toUpperCase() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Nota n = new Nota();
                    n.setId(rs.getInt("id"));
                    n.setFolio(rs.getString("folio"));
                    n.setClienteId(rs.getInt("cliente_id"));
                    n.setNombreCliente(rs.getString("nombre_cliente"));
                    n.setFechaRecepcion(rs.getString("fecha_recepcion"));
                    n.setFechaEntregaPrometida(rs.getString("fecha_entrega_prometida"));
                    n.setFechaEntregaReal(rs.getString("fecha_entrega_real"));
                    n.setEstado(rs.getString("estado"));
                    n.setTotal(rs.getDouble("total"));
                    n.setACuenta(rs.getDouble("a_cuenta"));
                    n.setResta(rs.getDouble("resta"));
                    n.setAtendio(rs.getString("atendio"));
                    n.setObservaciones(rs.getString("observaciones"));
                    lista.add(n);
                }
            }
        }
        return lista;
    }

    /**
     * Marca una nota como ENTREGADA y liquida el saldo (resta = 0, a_cuenta = total).
     */
    public void marcarEntregada(int notaId, String fechaEntregaReal) throws SQLException {
        String sql = "UPDATE nota SET estado = 'ENTREGADA', fecha_entrega_real = ?, "
                + "a_cuenta = total, resta = 0.0 WHERE id = ?;";
        try (Connection conn = ConexionSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fechaEntregaReal);
            ps.setInt(2, notaId);
            ps.executeUpdate();
        }
    }

    private String vacioANull(String texto) {
        if (texto == null) return null;
        String t = texto.trim();
        return t.isEmpty() ? null : t;
    }
}