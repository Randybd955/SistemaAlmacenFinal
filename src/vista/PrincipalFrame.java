package vista;

import dao.ProductoDAO;
import dao.UsuarioDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Producto;
import modelo.Usuario;
import patrones.EntidadFactory;

// POO - Herencia: PrincipalFrame hereda de JFrame para construir la ventana principal
public class PrincipalFrame extends JFrame {

    // POO - Encapsulamiento: atributos privados restringidos al ámbito de PrincipalFrame
    private Usuario usuarioActual;
    private JTabbedPane pestanas;

    // Patrón de diseño DAO: delega las operaciones de persistencia a clases DAO especializadas
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ProductoDAO productoDAO = new ProductoDAO();

    private JTable tablaProductos;
    private DefaultTableModel modeloProductos;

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
        setLayout(new BorderLayout());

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

        pestanas = new JTabbedPane();
        pestanas.addTab("Gestión de Productos", crearPanelProductos());
        pestanas.addTab("Gestión de Usuarios", crearPanelUsuarios());
        add(pestanas, BorderLayout.CENTER);

        cargarProductos();
        cargarUsuarios();
    }

    private JPanel crearPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // POO - Polimorfismo: sobrescritura (@Override) de isCellEditable en DefaultTableModel
        modeloProductos = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Marca", "Categoría", "Precio", "Cantidad Disponible"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloProductos);
        panel.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        // Al hacer clic en un producto del listado, abre el formulario emergente con Guardar y Eliminar
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaProductos.getSelectedRow();
                if (fila >= 0) {
                    int id = Integer.parseInt(modeloProductos.getValueAt(fila, 0).toString());
                    String nom = modeloProductos.getValueAt(fila, 1).toString();
                    String mar = modeloProductos.getValueAt(fila, 2).toString();
                    String cat = modeloProductos.getValueAt(fila, 3).toString();
                    double pre = Double.parseDouble(modeloProductos.getValueAt(fila, 4).toString());
                    int stk = Integer.parseInt(modeloProductos.getValueAt(fila, 5).toString());

                    // Patrón de diseño Factory: crea la instancia de Producto a partir de la fila seleccionada
                    Producto seleccionado = EntidadFactory.crearProducto(id, nom, mar, cat, pre, stk);
                    abrirFormularioProducto(seleccionado);
                    tablaProductos.clearSelection();
                }
            }
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnVolver = new JButton("Volver");

        btnNuevo.addActionListener(e -> abrirFormularioProducto(null));
        btnVolver.addActionListener(e -> pestanas.setSelectedIndex(0));

        botones.add(btnNuevo);
        botones.add(btnVolver);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    private void abrirFormularioProducto(Producto prod) {
        JDialog dlg = new JDialog(this, prod == null ? "Nuevo Producto" : "Editar / Eliminar Producto", true);
        dlg.setSize(370, 270);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JTextField tNombre = new JTextField(prod != null ? prod.getNombreProducto() : "");
        JTextField tMarca = new JTextField(prod != null ? prod.getMarcaProducto() : "");
        JTextField tCategoria = new JTextField(prod != null ? prod.getCategoriaProducto() : "");
        JTextField tPrecio = new JTextField(prod != null ? String.valueOf(prod.getPrecioProducto()) : "");
        JTextField tStock = new JTextField(prod != null ? String.valueOf(prod.getStockProducto()) : "");

        form.add(new JLabel("Nombre:"));
        form.add(tNombre);
        form.add(new JLabel("Marca:"));
        form.add(tMarca);
        form.add(new JLabel("Categoría:"));
        form.add(tCategoria);
        form.add(new JLabel("Precio:"));
        form.add(tPrecio);
        form.add(new JLabel("Cantidad disponible:"));
        form.add(tStock);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnGuardar = new JButton("Guardar");
        panelBotones.add(btnGuardar);

        if (prod != null) {
            JButton btnEliminar = new JButton("Eliminar");
            btnEliminar.addActionListener(e -> {
                // Patrón de diseño DAO: elimina el producto en la base de datos mediante productoDAO
                if (productoDAO.eliminar(prod.getId())) {
                    cargarProductos();
                    dlg.dispose();
                    JOptionPane.showMessageDialog(this, "Producto eliminado.");
                } else {
                    JOptionPane.showMessageDialog(dlg, "No se pudo eliminar el producto.");
                }
            });
            panelBotones.add(btnEliminar);
        }

        btnGuardar.addActionListener(e -> {
            try {
                String nom = tNombre.getText().trim();
                String mar = tMarca.getText().trim();
                String cat = tCategoria.getText().trim();
                if (nom.isEmpty() || mar.isEmpty() || cat.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Complete todos los campos del producto.");
                    return;
                }
                double pre = Double.parseDouble(tPrecio.getText().trim().replace(",", "."));
                int stk = Integer.parseInt(tStock.getText().trim());

                boolean ok;
                if (prod == null) {
                    // Patrón Factory + Patrón DAO: construye e inserta un nuevo producto
                    Producto nuevo = EntidadFactory.crearProducto(0, nom, mar, cat, pre, stk);
                    ok = productoDAO.insertar(nuevo);
                } else {
                    // Patrón Factory + Patrón DAO: construye el producto actualizado y persiste cambios
                    Producto editado = EntidadFactory.crearProducto(prod.getId(), nom, mar, cat, pre, stk);
                    ok = productoDAO.actualizar(editado);
                }

                if (ok) {
                    cargarProductos();
                    dlg.dispose();
                    JOptionPane.showMessageDialog(this, prod == null ? "Producto agregado." : "Producto actualizado.");
                } else {
                    JOptionPane.showMessageDialog(dlg, "No se pudo guardar el producto.");
                }
            } catch (NumberFormatException ex) {
            	JOptionPane.showMessageDialog(dlg, "El precio debe ser un número válido (decimal o entero) y la cantidad disponible un número entero.");
            }
        });

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(panelBotones, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void cargarProductos() {
        modeloProductos.setRowCount(0);
        // Patrón de diseño DAO: obtiene todos los productos desde productoDAO
        List<Producto> lista = productoDAO.listarTodos();
        for (Producto p : lista) {
            modeloProductos.addRow(new Object[]{
                p.getId(),
                p.getNombreProducto(),
                p.getMarcaProducto(),
                p.getCategoriaProducto(),
                p.getPrecioProducto(),
                p.getStockProducto()
            });
        }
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

        form.add(new JLabel("ID:"));
        form.add(txtUserId);
        form.add(new JLabel("UserName:"));
        form.add(txtUserUsuario);
        form.add(new JLabel("Nombre:"));
        form.add(txtUserNombre);
        form.add(new JLabel("Apellido:"));
        form.add(txtUserApellido);
        form.add(new JLabel("Teléfono:"));
        form.add(txtUserTelefono);
        form.add(new JLabel("Email:"));
        form.add(txtUserEmail);
        form.add(new JLabel("Contraseña:"));
        form.add(txtUserPass);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnCrear = new JButton("Crear");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnVolver = new JButton("Volver");

        botones.add(btnCrear);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnVolver);
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        btnCrear.addActionListener(e -> {
            String userName = txtUserUsuario.getText().trim();
            String nombre = txtUserNombre.getText().trim();
            String apellido = txtUserApellido.getText().trim();
            String telefono = txtUserTelefono.getText().trim();
            String email = txtUserEmail.getText().trim();
            String pass = new String(txtUserPass.getPassword()).trim();

            if (userName.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Completa UserName, Nombre, Apellido y Contraseña.");
                return;
            }

            Usuario nuevo = EntidadFactory.crearUsuario(0, userName, nombre, apellido, telefono, email, pass);
            if (usuarioDAO.registrar(nuevo)) {
                cargarUsuarios();
                txtUserId.setText("");
                txtUserUsuario.setText("");
                txtUserNombre.setText("");
                txtUserApellido.setText("");
                txtUserTelefono.setText("");
                txtUserEmail.setText("");
                txtUserPass.setText("");
                JOptionPane.showMessageDialog(panel, "Usuario creado correctamente.");
            } else {
                JOptionPane.showMessageDialog(panel, "No se pudo crear el usuario (verifica si el UserName ya existe).");
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        panel.add(norte, BorderLayout.NORTH);

        // POO - Polimorfismo: sobrescritura (@Override) de isCellEditable en DefaultTableModel
        modeloUsuarios = new DefaultTableModel(
                new String[]{"ID", "UserName", "Nombre", "Apellido", "Teléfono", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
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

            // Patrón Factory + Patrón DAO: crea el objeto Usuario y actualiza el registro en BD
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
            // Patrón de diseño DAO: elimina el usuario en la base de datos mediante usuarioDAO
            if (usuarioDAO.eliminar(id)) {
                cargarUsuarios();
                limpiarUsuarios();
                JOptionPane.showMessageDialog(this, "Usuario eliminado.");
            }
        });

        btnLimpiar.addActionListener(e -> limpiarUsuarios());
        btnVolver.addActionListener(e -> pestanas.setSelectedIndex(0));

        return panel;
    }

    private void cargarUsuarios() {
        modeloUsuarios.setRowCount(0);
        // Patrón de diseño DAO: obtiene el listado de usuarios desde usuarioDAO
        List<Usuario> lista = usuarioDAO.listarTodos();
        for (Usuario u : lista) {
            modeloUsuarios.addRow(new Object[]{
                u.getId(),
                u.getUserName(),
                u.getNombre(),
                u.getApellido(),
                u.getTelefono(),
                u.getEmail()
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