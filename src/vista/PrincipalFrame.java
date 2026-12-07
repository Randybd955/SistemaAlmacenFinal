package vista;


import dao.ProductoDAO;
import dao.UsuarioDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Producto;
import modelo.Usuario;
import patrones.EntidadFactory;

public class PrincipalFrame extends JFrame {
    private Usuario usuarioActual;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ProductoDAO productoDAO = new ProductoDAO();

    private JTable tablaProductos;
    private DefaultTableModel modeloProductos;
    private JTextField txtProdId, txtProdNombre, txtProdMarca, txtProdCategoria, txtProdPrecio, txtProdStock;

    private JTable tablaUsuarios;
    private DefaultTableModel modeloUsuarios;
    private JTextField txtUserId, txtUserUsuario, txtUserNombre, txtUserApellido, txtUserTelefono, txtUserEmail;
    private JPasswordField txtUserPass;

    public PrincipalFrame(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("Sistema de Almacén - Sesión: " + usuarioActual.getUserName());
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        barraSuperior.add(new JLabel(usuarioActual.obtenerDetalleRol()), BorderLayout.WEST);

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        barraSuperior.add(btnCerrarSesion, BorderLayout.EAST);
        add(barraSuperior, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Gestión de Productos", crearPanelProductos());
        pestanas.addTab("Gestión de Usuarios", crearPanelUsuarios());
        add(pestanas, BorderLayout.CENTER);

        cargarProductos();
        cargarUsuarios();
    }

    private JPanel crearPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        txtProdId = new JTextField();
        txtProdId.setEditable(false);
        txtProdNombre = new JTextField();
        txtProdMarca = new JTextField();
        txtProdCategoria = new JTextField();
        txtProdPrecio = new JTextField();
        txtProdStock = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtProdId);
        form.add(new JLabel("Nombre Producto:")); form.add(txtProdNombre);
        form.add(new JLabel("Marca:")); form.add(txtProdMarca);
        form.add(new JLabel("Categoría:")); form.add(txtProdCategoria);
        form.add(new JLabel("Precio:")); form.add(txtProdPrecio);
        form.add(new JLabel("Stock:")); form.add(txtProdStock);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        botones.add(btnAgregar); botones.add(btnActualizar); botones.add(btnEliminar); botones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        panel.add(norte, BorderLayout.NORTH);

        modeloProductos = new DefaultTableModel(new String[]{"ID", "Nombre", "Marca", "Categoría", "Precio", "Stock"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaProductos = new JTable(modeloProductos);
        panel.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaProductos.getSelectedRow();
            if (fila >= 0) {
                txtProdId.setText(modeloProductos.getValueAt(fila, 0).toString());
                txtProdNombre.setText(modeloProductos.getValueAt(fila, 1).toString());
                txtProdMarca.setText(modeloProductos.getValueAt(fila, 2).toString());
                txtProdCategoria.setText(modeloProductos.getValueAt(fila, 3).toString());
                txtProdPrecio.setText(modeloProductos.getValueAt(fila, 4).toString());
                txtProdStock.setText(modeloProductos.getValueAt(fila, 5).toString());
            }
        });

        btnAgregar.addActionListener(e -> {
            try {
                String nom = txtProdNombre.getText().trim();
                String mar = txtProdMarca.getText().trim();
                String cat = txtProdCategoria.getText().trim();
                int pre = Integer.parseInt(txtProdPrecio.getText().trim());
                int stk = Integer.parseInt(txtProdStock.getText().trim());
                if (nom.isEmpty() || mar.isEmpty() || cat.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Complete todos los campos del producto.");
                    return;
                }
                Producto p = EntidadFactory.crearProducto(0, nom, mar, cat, pre, stk);
                if (productoDAO.insertar(p)) {
                    cargarProductos();
                    limpiarProductos();
                    JOptionPane.showMessageDialog(this, "Producto agregado.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio y Stock deben ser números enteros.");
            }
        });

        btnActualizar.addActionListener(e -> {
            if (txtProdId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla.");
                return;
            }
            try {
                int id = Integer.parseInt(txtProdId.getText());
                String nom = txtProdNombre.getText().trim();
                String mar = txtProdMarca.getText().trim();
                String cat = txtProdCategoria.getText().trim();
                int pre = Integer.parseInt(txtProdPrecio.getText().trim());
                int stk = Integer.parseInt(txtProdStock.getText().trim());
                Producto p = EntidadFactory.crearProducto(id, nom, mar, cat, pre, stk);
                if (productoDAO.actualizar(p)) {
                    cargarProductos();
                    limpiarProductos();
                    JOptionPane.showMessageDialog(this, "Producto actualizado.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio y Stock deben ser números enteros.");
            }
        });

        btnEliminar.addActionListener(e -> {
            if (txtProdId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla.");
                return;
            }
            int id = Integer.parseInt(txtProdId.getText());
            if (productoDAO.eliminar(id)) {
                cargarProductos();
                limpiarProductos();
                JOptionPane.showMessageDialog(this, "Producto eliminado.");
            }
        });

        btnLimpiar.addActionListener(e -> limpiarProductos());
        return panel;
    }

    private void cargarProductos() {
        modeloProductos.setRowCount(0);
        List<Producto> lista = productoDAO.listarTodos();
        for (Producto p : lista) {
            modeloProductos.addRow(new Object[]{
                p.getId(), p.getNombreProducto(), p.getMarcaProducto(),
                p.getCategoriaProducto(), p.getPrecioProducto(), p.getStockProducto()
            });
        }
    }

    private void limpiarProductos() {
        txtProdId.setText("");
        txtProdNombre.setText("");
        txtProdMarca.setText("");
        txtProdCategoria.setText("");
        txtProdPrecio.setText("");
        txtProdStock.setText("");
        tablaProductos.clearSelection();
    }

    private JPanel crearPanelUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        txtUserId = new JTextField();
        txtUserId.setEditable(false);
        txtUserUsuario = new JTextField();
        txtUserNombre = new JTextField();
        txtUserApellido = new JTextField();
        txtUserTelefono = new JTextField();
        txtUserEmail = new JTextField();
        txtUserPass = new JPasswordField();

        form.add(new JLabel("ID:")); form.add(txtUserId);
        form.add(new JLabel("UserName:")); form.add(txtUserUsuario);
        form.add(new JLabel("Nombre:")); form.add(txtUserNombre);
        form.add(new JLabel("Apellido:")); form.add(txtUserApellido);
        form.add(new JLabel("Teléfono:")); form.add(txtUserTelefono);
        form.add(new JLabel("Email:")); form.add(txtUserEmail);
        form.add(new JLabel("Contraseña:")); form.add(txtUserPass);
        form.add(new JLabel("")); form.add(new JLabel(""));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        botones.add(btnActualizar); botones.add(btnEliminar); botones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        panel.add(norte, BorderLayout.NORTH);

        modeloUsuarios = new DefaultTableModel(new String[]{"ID", "UserName", "Nombre", "Apellido", "Teléfono", "Email"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaUsuarios = new JTable(modeloUsuarios);
        panel.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaUsuarios.getSelectedRow();
            if (fila >= 0) {
                txtUserId.setText(modeloUsuarios.getValueAt(fila, 0).toString());
                txtUserUsuario.setText(modeloUsuarios.getValueAt(fila, 1).toString());
                txtUserNombre.setText(modeloUsuarios.getValueAt(fila, 2).toString());
                txtUserApellido.setText(modeloUsuarios.getValueAt(fila, 3).toString());
                txtUserTelefono.setText(modeloUsuarios.getValueAt(fila, 4).toString());
                txtUserEmail.setText(modeloUsuarios.getValueAt(fila, 5).toString());
            }
        });

        btnActualizar.addActionListener(e -> {
            if (txtUserId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.");
                return;
            }
            int id = Integer.parseInt(txtUserId.getText());
            String user = txtUserUsuario.getText().trim();
            String nom = txtUserNombre.getText().trim();
            String ape = txtUserApellido.getText().trim();
            String tel = txtUserTelefono.getText().trim();
            String mail = txtUserEmail.getText().trim();
            String pass = new String(txtUserPass.getPassword()).trim();

            if (user.isEmpty() || nom.isEmpty() || ape.isEmpty() || tel.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos (incluyendo contraseña) para actualizar.");
                return;
            }
            Usuario u = EntidadFactory.crearUsuario(id, user, nom, ape, tel, mail, pass);
            if (usuarioDAO.actualizar(u)) {
                cargarUsuarios();
                limpiarUsuarios();
                JOptionPane.showMessageDialog(this, "Usuario actualizado.");
            }
        });

        btnEliminar.addActionListener(e -> {
            if (txtUserId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.");
                return;
            }
            int id = Integer.parseInt(txtUserId.getText());
            if (id == usuarioActual.getId()) {
                JOptionPane.showMessageDialog(this, "No puedes eliminar el usuario con sesión activa.");
                return;
            }
            if (usuarioDAO.eliminar(id)) {
                cargarUsuarios();
                limpiarUsuarios();
                JOptionPane.showMessageDialog(this, "Usuario eliminado.");
            }
        });

        btnLimpiar.addActionListener(e -> limpiarUsuarios());
        return panel;
    }

    private void cargarUsuarios() {
        modeloUsuarios.setRowCount(0);
        List<Usuario> lista = usuarioDAO.listarTodos();
        for (Usuario u : lista) {
            modeloUsuarios.addRow(new Object[]{
                u.getId(), u.getUserName(), u.getNombre(),
                u.getApellido(), u.getTelefono(), u.getEmail()
            });
        }
    }

    private void limpiarUsuarios() {
        txtUserId.setText("");
        txtUserUsuario.setText("");
        txtUserNombre.setText("");
        txtUserApellido.setText("");
        txtUserTelefono.setText("");
        txtUserEmail.setText("");
        txtUserPass.setText("");
        tablaUsuarios.clearSelection();
    }
}


