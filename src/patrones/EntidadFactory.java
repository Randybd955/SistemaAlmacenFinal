package patrones;


import modelo.Producto;
import modelo.Usuario;

public class EntidadFactory {

    public static Usuario crearUsuario(int id, String userName, String nombre, String apellido, String telefono, String email, String password) {
        return new Usuario(id, userName, nombre, apellido, telefono, email, password);
    }

    public static Producto crearProducto(int id, String nombreProducto, String marcaProducto, String categoriaProducto, int precioProducto, int stockProducto) {
        return new Producto(id, nombreProducto, marcaProducto, categoriaProducto, precioProducto, stockProducto);
    }
}


