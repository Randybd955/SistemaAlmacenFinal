package modelo;


public class Producto {
    private int id;
    private String nombreProducto;
    private String marcaProducto;
    private String categoriaProducto;
    private double precioProducto;
    private int stockProducto;

    public Producto() {}

    public Producto(int id, String nombreProducto, String marcaProducto, String categoriaProducto, double precioproducto2, int stockProducto) {
        this.id = id;
        this.nombreProducto = nombreProducto;
        this.marcaProducto = marcaProducto;
        this.categoriaProducto = categoriaProducto;
        this.precioProducto = precioproducto2;
        this.stockProducto = stockProducto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getMarcaProducto() { return marcaProducto; }
    public void setMarcaProducto(String marcaProducto) { this.marcaProducto = marcaProducto; }

    public String getCategoriaProducto() { return categoriaProducto; }
    public void setCategoriaProducto(String categoriaProducto) { this.categoriaProducto = categoriaProducto; }

    public double getPrecioProducto() { return precioProducto; }
    public void setPrecioProducto(double precioProducto) { this.precioProducto = precioProducto; }

    public int getStockProducto() { return stockProducto; }
    public void setStockProducto(int stockProducto) { this.stockProducto = stockProducto; }
}


