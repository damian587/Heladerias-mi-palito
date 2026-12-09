package cl.duoc.heladeria.model;

public class Trabajador {
    private int id;
    private String nombre;
    private String apellido;
    private String correo;
    private String rol;

    public Trabajador() {
    }

    public Trabajador(int id, String nombre, String apellido, String correo, String rol) {
        setId(id);
        setNombre(nombre);
        setApellido(apellido);
        setCorreo(correo);
        setRol(rol);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        this.id = id;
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

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese apellido");
        }
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Correo inválido");
        }
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        if (!"Administrador".equals(rol) && !"Cajero".equals(rol)) {
            throw new IllegalArgumentException("Rol inválido");
        }
        this.rol = rol;
    }

    @Override
    public String toString() {
        return nombre + " " + apellido;
    }
}
