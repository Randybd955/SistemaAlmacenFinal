package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Producto;
import patrones.EntidadFactory;

public class ProductoDAO {

    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return lista;

        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM productos LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            java.sql.ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                System.out.println("Columna " + i + ": " + meta.getColumnName(i));
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertar(Producto p) {
        String sql = "INSERT INTO productos (`Nombre Producto`, MarcaProducto, `Categoria Producto`, " +
                     "`Precio Producto`, StockProducto) VALUES (?, ?, ?, ?, ?)";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getMarcaProducto());
            ps.setString(3, p.getCategoriaProducto());
            ps.setInt(4, p.getPrecioProducto());
            ps.setInt(5, p.getStockProducto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar producto: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET `Nombre Producto` = ?, MarcaProducto = ?, " +
                     "`Categoria Producto` = ?, `Precio Producto` = ?, StockProducto = ? " +
                     "WHERE idProducto = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getMarcaProducto());
            ps.setString(3, p.getCategoriaProducto());
            ps.setInt(4, p.getPrecioProducto());
            ps.setInt(5, p.getStockProducto());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int idProducto) {
        String sql = "DELETE FROM productos WHERE idProducto = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
        }
        return false;
    }
}

