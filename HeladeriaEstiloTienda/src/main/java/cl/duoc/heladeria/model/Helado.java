package cl.duoc.heladeria.model;

import java.time.LocalDate;

public abstract class Helado implements Calculable {
    private String codigo;
    private String nombre;
    private int precio;
    private String tamano;
    private LocalDate fecha;
    private String estado;
    private String sabor;
    private Trabajador trabajador;

    public Helado() {
    }

    public Helado(String codigo, String nombre, int precio, String tamano, LocalDate fecha, String estado, String sabor, Trabajador trabajador) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecio(precio);
        setTamano(tamano);
        setFecha(fecha);
        setEstado(estado);
        setSabor(sabor);
        setTrabajador(trabajador);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("HEL-[0-9]{4}")) {
            throw new IllegalArgumentException("Código debe tener formato HEL-0001");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese nombre");
        }
        this.nombre = nombre;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if (precio <= 0 || precio > 1000000) {
            throw new IllegalArgumentException("Precio entre 1 y 1000000");
        }
        this.precio = precio;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (!"Pequeño".equals(tamano) && !"Mediano".equals(tamano) && !"Grande".equals(tamano)) {
            throw new IllegalArgumentException("Seleccione tamaño");
        }
        this.tamano = tamano;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Ingrese fecha");
        }
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!"Disponible".equals(estado) && !"Agotado".equals(estado) && !"Descontinuado".equals(estado)) {
            throw new IllegalArgumentException("Estado inválido");
        }
        this.estado = estado;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null || sabor.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese sabor");
        }
        this.sabor = sabor;
    }

    public Trabajador getTrabajador() {
        return trabajador;
    }

    public void setTrabajador(Trabajador trabajador) {
        if (trabajador == null) {
            throw new IllegalArgumentException("Seleccione trabajador");
        }
        this.trabajador = trabajador;
    }

    public int recargo() {
        if (tamano.equals("Mediano")) {
            return 500;
        } else if (tamano.equals("Grande")) {
            return 1000;
        }
        return 0;
    }

    public abstract String getTipo();

    public String mostrarInformacion() {
        return nombre + " / " + sabor + " / $" + calcularPrecioFinal();
    }
}
