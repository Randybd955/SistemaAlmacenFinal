package dao;



import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Usuario;
import patrones.EntidadFactory;

/*
 * PATRÓN DE DISEÑO UTILIZADO: Singleton (vía ConexionBD.getInstancia()) y Factory Method (vía EntidadFactory).
 * UBICACIÓN: Métodos de acceso a datos de la tabla 'usuarios'.
 * PROPÓSITO: Centralizar operaciones de login, registro, consulta, actualización y eliminación de usuarios.
 */
public class UsuarioDAO {
	// Patrón DAO + Factory: valida credenciales y construye el Usuario mediante EntidadFactory
    public Usuario autenticar(String userName, String password) {
        String sql = "SELECT idUser, UserName, Nombre, Apellido, Telefono, Email, Password " +
                     "FROM usuarios WHERE UserName = ? AND Password = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, userName);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return EntidadFactory.crearUsuario(
                        rs.getInt("idUser"),
                        rs.getString("UserName"),
                        rs.getString("Nombre"),
                        rs.getString("Apellido"),
                        rs.getString("Telefono"),
                        rs.getString("Email"),
                        rs.getString("Password")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        }
        return null;
    }
 // Patrón DAO: consulta existencia de UserName en la tabla usuarios
    public boolean existeUserName(String userName) {
        String sql = "SELECT 1 FROM usuarios WHERE UserName = ? LIMIT 1";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar nombre de usuario: " + e.getMessage());
        }
        return false;
    }
 // Patrón DAO: inserta un nuevo registro de Usuario usando consulta preparada
    public boolean registrar(Usuario u) {
        String sql = "INSERT INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar usuario: " + e.getMessage());
        }
        return false;
    }
 // Patrón DAO + Factory: obtiene la lista de usuarios instanciándolos con EntidadFactory
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUser, UserName, Nombre, Apellido, Telefono, Email, Password " +
                     "FROM usuarios ORDER BY idUser ASC";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return lista;

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(EntidadFactory.crearUsuario(
                    rs.getInt("idUser"),
                    rs.getString("UserName"),
                    rs.getString("Nombre"),
                    rs.getString("Apellido"),
                    rs.getString("Telefono"),
                    rs.getString("Email"),
                    rs.getString("Password")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }
 // Patrón DAO: actualiza los datos de un usuario existente por idUser
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE usuarios SET UserName = ?, Nombre = ?, Apellido = ?, " +
                     "Telefono = ?, Email = ?, Password = ? WHERE idUser = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.setInt(7, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
        }
        return false;
    }
 // Patrón DAO: elimina un usuario de la tabla usuarios por idUser
    public boolean eliminar(int idUser) {
        String sql = "DELETE FROM usuarios WHERE idUser = ?";
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
        }
        return false;
    }
}