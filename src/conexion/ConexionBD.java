package conexion;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * PATRÓN DE DISEÑO UTILIZADO: Singleton
 * UBICACIÓN: Clase ConexionBD (instancia única y método getInstancia())
 * PROPÓSITO: Garantizar una única vía centralizada de conexión hacia la base de datos remota MySQL en Aiven.
 */
public class ConexionBD {

    private static ConexionBD instancia;
    private Connection conexion;

    private static final String JDBC_URL = "jdbc:mysql://mysql-2773bfae-mysql-p1.g.aivencloud.com:12384/almacenitlafinal?sslMode=REQUIRED&serverTimezone=UTC";
    private static final String USERNAME = "estudiantes";
    private static final String PASSWORD = "TU_PASSWORD_AQUI";

    private ConexionBD() {
        conectar();
    }

    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    private void conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.conexion = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
            System.out.println("Conexión exitosa a la base de datos remota Aiven (almacenitlafinal)." );
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontró el driver JDBC de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar a MySQL remoto: " + e.getMessage());
        }
    }

    public Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conectar();
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar el estado de la conexión: " + e.getMessage());
        }
        return conexion;
    }
}