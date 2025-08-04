import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

// MODELO
class Producto {
    private int id;
    private String nombre;
    private double precio;
    private int stock;

    public Producto(int id, String nombre, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setStock(int stock) { this.stock = stock; }
}

// VIEWMODEL
class Modeloproducto {
    private Producto modelo;
    
    public Modeloproducto(Producto modelo) {
        this.modelo = modelo;
    }
    
    public String getNombre() { return modelo.getNombre(); }
    public String getPrecio() { return String.format("$%.2f", modelo.getPrecio()); }
    public String getStock() { return String.valueOf(modelo.getStock()); }
    
    public void actualizarDatos(String nombre, double precio, int stock) {
        modelo.setNombre(nombre);
        modelo.setPrecio(precio);
        modelo.setStock(stock);
    }
}

// CONTROLADOR
class Controlador {
    private List<Producto> productos = new ArrayList<>();
    private int contadorId = 1;

    // CRUD Operations
    public void crearProducto(String nombre, double precio, int stock) {
        productos.add(new Producto(contadorId++, nombre, precio, stock));
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(productos);
    }

    public boolean actualizarProducto(int id, String nombre, double precio, int stock) {
        for (Producto producto : productos) {
            if (producto.getId() == id) {
                producto.setNombre(nombre);
                producto.setPrecio(precio);
                producto.setStock(stock);
                return true;
            }
        }
        return false;
    }

    public boolean eliminarProducto(int id) {
        return productos.removeIf(producto -> producto.getId() == id);
    }
    
    public Producto buscarPorId(int id) {
        for (Producto producto : productos) {
            if (producto.getId() == id) {
                return producto;
            }
        }
        return null;
    }
}

// VISTA
public class Vistamodelo extends JFrame {
    private Controlador controlador = new Controlador();
    private JTable tabla;
    private ModeloTablaProducto modeloTabla;

    public Vistamodelo() {
        super("Gestión de Productos MVVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Crear modelo de tabla
        modeloTabla = new ModeloTablaProducto();
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Panel principal con borde
        JPanel panelPrincipal = new JPanel(new BorderLayout(5, 5));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel de tabla con scroll
        JScrollPane scrollPane = new JScrollPane(tabla);
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotones = crearPanelBotones();
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        
        add(panelPrincipal, BorderLayout.CENTER);
        
        // Barra de estado
        JLabel lblEstado = new JLabel(" Listo");
        lblEstado.setBorder(BorderFactory.createEtchedBorder());
        add(lblEstado, BorderLayout.SOUTH);

        // Datos de ejemplo
        cargarDatosEjemplo();
        actualizarTabla();
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Acciones"));
        
        // Botones
        JButton btnCrear = new JButton("Nuevo Producto");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar Lista");
        
        // Iconos para los botones
        btnCrear.setIcon(new ImageIcon("src/add.png"));
        btnEditar.setIcon(new ImageIcon("src/edit.png"));
        btnEliminar.setIcon(new ImageIcon("src/delete.png"));
        btnActualizar.setIcon(new ImageIcon("src/refresh.png"));
        
        // Acciones
        btnCrear.addActionListener(e -> mostrarDialogoCrear());
        btnEditar.addActionListener(e -> mostrarDialogoEditar());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnActualizar.addActionListener(e -> actualizarTabla());
        
        panel.add(btnCrear);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnActualizar);
        
        return panel;
    }

    private void mostrarDialogoCrear() {
        JPanel panelFormulario = crearPanelFormulario(null);
        
        int resultado = JOptionPane.showConfirmDialog(
            this, 
            panelFormulario, 
            "Nuevo Producto", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (resultado == JOptionPane.OK_OPTION) {
            try {
                String nombre = ((JTextField)panelFormulario.getComponent(1)).getText();
                double precio = Double.parseDouble(((JTextField)panelFormulario.getComponent(3)).getText());
                int stock = Integer.parseInt(((JTextField)panelFormulario.getComponent(5)).getText());
                
                controlador.crearProducto(nombre, precio, stock);
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "Producto creado con éxito");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error en los datos numéricos", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarDialogoEditar() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto primero");
            return;
        }
        
        Producto producto = modeloTabla.getProductoAt(filaSeleccionada);
        JPanel panelFormulario = crearPanelFormulario(producto);
        
        int resultado = JOptionPane.showConfirmDialog(
            this, 
            panelFormulario, 
            "Editar Producto", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (resultado == JOptionPane.OK_OPTION) {
            try {
                String nombre = ((JTextField)panelFormulario.getComponent(1)).getText();
                double precio = Double.parseDouble(((JTextField)panelFormulario.getComponent(3)).getText());
                int stock = Integer.parseInt(((JTextField)panelFormulario.getComponent(5)).getText());
                
                controlador.actualizarProducto(producto.getId(), nombre, precio, stock);
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "Producto actualizado con éxito");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error en los datos numéricos", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel crearPanelFormulario(Producto producto) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtNombre = new JTextField(15);
        JTextField txtPrecio = new JTextField(15);
        JTextField txtStock = new JTextField(15);
        
        if (producto != null) {
            txtNombre.setText(producto.getNombre());
            txtPrecio.setText(String.valueOf(producto.getPrecio()));
            txtStock.setText(String.valueOf(producto.getStock()));
        }
        
        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Precio:"));
        panel.add(txtPrecio);
        panel.add(new JLabel("Stock:"));
        panel.add(txtStock);
        
        return panel;
    }

    private void eliminarProducto() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto primero");
            return;
        }
        
        Producto producto = modeloTabla.getProductoAt(filaSeleccionada);
        int confirmacion = JOptionPane.showConfirmDialog(
            this, 
            "¿Está seguro que desea eliminar el producto " + producto.getNombre() + "?", 
            "Confirmar Eliminación", 
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            controlador.eliminarProducto(producto.getId());
            actualizarTabla();
            JOptionPane.showMessageDialog(this, "Producto eliminado con éxito");
        }
    }

    private void actualizarTabla() {
        modeloTabla.actualizarProductos(controlador.listarProductos());
    }

    private void cargarDatosEjemplo() {
        controlador.crearProducto("Laptop HP 15", 899.99, 50);
        controlador.crearProducto("Mouse Inalámbrico", 25.50, 120);
        controlador.crearProducto("Teclado Mecánico", 99.99, 35);
    }

    // Modelo de tabla personalizado
    class ModeloTablaProducto extends javax.swing.table.AbstractTableModel {
        private List<Producto> productos = new ArrayList<>();
        private String[] columnas = {"ID", "Nombre", "Precio", "Stock"};

        public void actualizarProductos(List<Producto> nuevosProductos) {
            this.productos = nuevosProductos;
            fireTableDataChanged();
        }

        public Producto getProductoAt(int row) {
            return productos.get(row);
        }

        @Override
        public int getRowCount() {
            return productos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnas[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Integer.class;
                case 1: return String.class;
                case 2: return Double.class;
                case 3: return Integer.class;
                default: return Object.class;
            }
        }

        @Override
        public Object getValueAt(int row, int column) {
            Producto producto = productos.get(row);
            switch (column) {
                case 0: return producto.getId();
                case 1: return producto.getNombre();
                case 2: return producto.getPrecio();
                case 3: return producto.getStock();
                default: return null;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Establecer look and feel de sistema
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            Vistamodelo frame = new Vistamodelo();
            frame.setVisible(true);
        });
    }
}
