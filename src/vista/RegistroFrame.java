package vista;


import dao.UsuarioDAO;
import java.awt.*;
import javax.swing.*;
import modelo.Usuario;
import patrones.EntidadFactory;

public class RegistroFrame extends JFrame {
    private JTextField txtUserName, txtNombre, txtApellido, txtTelefono, txtEmail;
    private JPasswordField txtPassword, txtConfirmar;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private JFrame ventanaAnterior;

    public RegistroFrame(JFrame ventanaAnterior) {
        this.ventanaAnterior = ventanaAnterior;
        setTitle("Registro de Usuario");
        setSize(430, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        panel.add(new JLabel("Nombre de Usuario:"));
        txtUserName = new JTextField();
        panel.add(txtUserName);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Apellido:"));
        txtApellido = new JTextField();
        panel.add(txtApellido);

        panel.add(new JLabel("Teléfono:"));
        txtTelefono = new JTextField();
        panel.add(txtTelefono);

        panel.add(new JLabel("Correo Electrónico:"));
        txtEmail = new JTextField();
        panel.add(txtEmail);

        panel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        panel.add(new JLabel("Confirmar Contraseña:"));
        txtConfirmar = new JPasswordField();
        panel.add(txtConfirmar);

        JButton btnGuardar = new JButton("Registrar");
        JButton btnVolver = new JButton("Volver");
        panel.add(btnGuardar);
        panel.add(btnVolver);

        add(panel);

        btnGuardar.addActionListener(e -> registrarUsuario());
        btnVolver.addActionListener(e -> volver());
    }

    private void registrarUsuario() {
        String userName = txtUserName.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        String confirm = new String(txtConfirmar.getPassword()).trim();

        Object[][] campos = {
                {userName, "Nombre de Usuario", txtUserName},
                {nombre, "Nombre", txtNombre},
                {apellido, "Apellido", txtApellido},
                {telefono, "Teléfono", txtTelefono},
                {email, "Correo Electrónico", txtEmail},
                {pass, "Contraseña", txtPassword},
                {confirm, "Confirmar Contraseña", txtConfirmar}
            };

            for (Object[] campo : campos) {
                if (((String) campo[0]).isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Falta llenar el campo: " + campo[1] + ".", "Campo faltante", JOptionPane.WARNING_MESSAGE);
                    ((java.awt.Component) campo[2]).requestFocus();
                    return;
                }
            }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (usuarioDAO.existeUserName(userName)) {
            JOptionPane.showMessageDialog(this, "El nombre de usuario ya está en uso.", "Usuario duplicado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Usuario nuevo = EntidadFactory.crearUsuario(0, userName, nombre, apellido, telefono, email, pass);
        if (usuarioDAO.registrar(nuevo)) {
            JOptionPane.showMessageDialog(this, "Usuario registrado exitosamente.");
            volver();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void volver() {
        if (ventanaAnterior != null) {
            ventanaAnterior.setVisible(true);
        }
        dispose();
    }
}


