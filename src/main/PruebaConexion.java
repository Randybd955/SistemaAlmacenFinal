package main;


import conexion.ConexionBD;
import java.sql.Connection;

public class PruebaConexion {
    public static void main(String[] args) {
        Connection cn = ConexionBD.getInstancia().getConexion();
        if (cn != null) {
            System.out.println("¡Todo conectado correctamente!");
        } else {
            System.out.println("Falló la conexión.");
        }
    }
}