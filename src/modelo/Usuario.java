package modelo;

public class Usuario extends Persona {
    private String userName;
    private String password;

    public Usuario() {
        super();
    }

    public Usuario(int id, String userName, String nombre, String apellido, String telefono, String email, String password) {
        super(id, nombre, apellido, telefono, email);
        this.userName = userName;
        this.password = password;
    }

    @Override
    public String obtenerDetalleRol() {
        return "Usuario del sistema: " + userName + " (" + getNombre() + " " + getApellido() + ")";
    }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}


