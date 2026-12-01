package filey.bd.jdbc;

import filey.bd.BDException;
import filey.bd.ConexionBD;
import filey.bd.PagoDAO;
import filey.modelo.Editorial;
import filey.modelo.EstadoStand;
import filey.modelo.Pago;
import filey.modelo.Reservacion;
import filey.modelo.Stand;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC de PagoDAO para registrar y consultar pagos de reservaciones. */
public class PagoDAOJdbc implements PagoDAO {
    private static final String SELECT =
            "SELECT p.id, p.fecha_pago, p.monto, p.metodo_pago, p.referencia, "
          + "r.identificador, r.fecha_reservacion, r.fecha_limite_pago, r.monto_total, r.monto_pagado, "
          + "e.id AS e_id, e.nombre AS e_nombre, e.correo AS e_correo, e.aprobada AS e_aprobada, "
          + "s.numero AS s_numero, s.ancho AS s_ancho, s.largo AS s_largo, "
          + "s.costo_m2 AS s_costo_m2, s.estado AS s_estado "
          + "FROM pago p "
          + "JOIN reservacion r ON p.reservacion_id = r.identificador "
          + "JOIN editorial e ON r.editorial_id = e.id "
          + "JOIN stand s ON r.stand_numero = s.numero";

    private final ConexionBD conexion;

    public PagoDAOJdbc(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public int siguienteId() {
        try (Connection con = conexion.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 AS sig FROM pago");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("sig") : 1;
        } catch (SQLException e) {
            throw new BDException("Error al calcular el siguiente id de pago: " + e.getMessage(), e);
        }
    }

    @Override
    public Pago registrar(Pago pago) {
        try (Connection con = conexion.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO pago (id, reservacion_id, fecha_pago, monto, metodo_pago, referencia) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, pago.getId());
            ps.setString(2, pago.getReservacion().getIdentificador());
            ps.setDate(3, Date.valueOf(pago.getFechaPago()));
            ps.setDouble(4, pago.getMonto());
            ps.setString(5, pago.getMetodoPago());
            ps.setString(6, pago.getReferencia());
            ps.executeUpdate();
            return pago;
        } catch (SQLException e) {
            throw new BDException("Error al registrar el pago #" + pago.getId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pago> listarTodos() {
        try (Connection con = conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY p.id");
             ResultSet rs = ps.executeQuery()) {
            List<Pago> pagos = new ArrayList<>();
            while (rs.next()) {
                pagos.add(mapear(rs));
            }
            return pagos;
        } catch (SQLException e) {
            throw new BDException("Error al leer la tabla PAGO: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pago> listarPorMes(int anio, int mes) {
        try (Connection con = conexion.obtener();
             PreparedStatement ps = con.prepareStatement(
                     SELECT + " WHERE YEAR(p.fecha_pago) = ? AND MONTH(p.fecha_pago) = ? ORDER BY p.fecha_pago, p.id")) {
            ps.setInt(1, anio);
            ps.setInt(2, mes);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pago> pagos = new ArrayList<>();
                while (rs.next()) {
                    pagos.add(mapear(rs));
                }
                return pagos;
            }
        } catch (SQLException e) {
            throw new BDException("Error al consultar pagos del mes " + anio + "-" + String.format("%02d", mes) + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pago> listarPorEditorialYReservacion(int editorialId, String identificadorReservacion) {
        try (Connection con = conexion.obtener();
             PreparedStatement ps = con.prepareStatement(
                     SELECT + " WHERE e.id = ? AND r.identificador = ? ORDER BY p.fecha_pago, p.id")) {
            ps.setInt(1, editorialId);
            ps.setString(2, identificadorReservacion);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pago> pagos = new ArrayList<>();
                while (rs.next()) {
                    pagos.add(mapear(rs));
                }
                return pagos;
            }
        } catch (SQLException e) {
            throw new BDException("Error al consultar pagos de la editorial " + editorialId + " y reservación " + identificadorReservacion + ": " + e.getMessage(), e);
        }
    }

    private Pago mapear(ResultSet rs) throws SQLException {
        Editorial editorial = new Editorial(
                rs.getInt("e_id"),
                rs.getString("e_nombre"),
                rs.getString("e_correo"),
                rs.getBoolean("e_aprobada"));
        Stand stand = new Stand(
                rs.getInt("s_numero"),
                rs.getDouble("s_ancho"),
                rs.getDouble("s_largo"),
                rs.getDouble("s_costo_m2"),
                EstadoStand.valueOf(rs.getString("s_estado")));
        Reservacion reservacion = new Reservacion(
                rs.getString("identificador"),
                editorial,
                stand,
                rs.getDate("fecha_reservacion").toLocalDate(),
                rs.getDate("fecha_limite_pago").toLocalDate(),
                rs.getDouble("monto_total"),
                rs.getDouble("monto_pagado"));
        return new Pago(
                rs.getInt("id"),
                reservacion,
                rs.getDate("fecha_pago").toLocalDate(),
                rs.getDouble("monto"),
                rs.getString("metodo_pago"),
                rs.getString("referencia"));
    }
}
