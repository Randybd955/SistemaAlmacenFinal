package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Producto;

//Patrón DAO: centraliza las operaciones CRUD de Producto sobre la tabla productos
public class ProductoDAO {
	// Obtiene la conexión única mediante Singleton y consulta todos los productos
	public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return lista;

        String sql = "SELECT * FROM productos";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setId(rs.getInt("idProducto"));
                p.setNombreProducto(rs.getString("NombreProducto"));
                p.setMarcaProducto(rs.getString("MarcaProducto"));
                p.setCategoriaProducto(rs.getString("CategoriaProducto"));
                p.setPrecioProducto(rs.getDouble("PrecioProducto"));
                p.setStockProducto(rs.getInt("StockProducto"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    } 
    
	// Patrón DAO: encapsula la operación INSERT de Producto en MySQL
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO productos (NombreProducto, MarcaProducto, CategoriaProducto, " +
                     "PrecioProducto, StockProducto) VALUES (?, ?, ?, ?, ?)";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getMarcaProducto());
            ps.setString(3, p.getCategoriaProducto());
            ps.setDouble(4, p.getPrecioProducto());
            ps.setInt(5, p.getStockProducto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar producto: " + e.getMessage());
        }
        return false;
    }
 // Patrón DAO: encapsula la operación UPDATE de Producto por idProducto
    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET NombreProducto = ?, MarcaProducto = ?, " +
                     "CategoriaProducto = ?, PrecioProducto = ?, StockProducto = ? " +
                     "WHERE idProducto = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getMarcaProducto());
            ps.setString(3, p.getCategoriaProducto());
            ps.setDouble(4, p.getPrecioProducto());
            ps.setInt(5, p.getStockProducto());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
        }
        return false;
    }
 // Patrón DAO: encapsula la operación DELETE de Producto por idProducto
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

