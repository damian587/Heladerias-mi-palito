package cl.duoc.heladeria.model;

import java.time.LocalDate;

public class HeladoArtesanal extends Helado {
    private int bolas;
    private String base;
    private String envase;

    public HeladoArtesanal() {
    }

    public HeladoArtesanal(String codigo, String nombre, int precio, String tamano, LocalDate fecha, String estado, String sabor, Trabajador trabajador, int bolas, String base, String envase) {
        super(codigo, nombre, precio, tamano, fecha, estado, sabor, trabajador);
        setBolas(bolas);
        setBase(base);
        setEnvase(envase);
    }

    public int getBolas() {
        return bolas;
    }

    public void setBolas(int bolas) {
        if (bolas < 1 || bolas > 2) {
            throw new IllegalArgumentException("Cantidad de bolas: 1 o 2");
        }
        this.bolas = bolas;
    }

    public String getBase() {
        return base;
    }

    public void setBase(String base) {
        if (!"Leche".equals(base) && !"Agua".equals(base)) {
            throw new IllegalArgumentException("Base inválida");
        }
        this.base = base;
    }

    public String getEnvase() {
        return envase;
    }

    public void setEnvase(String envase) {
        if (!"Cono".equals(envase) && !"420 ml".equals(envase) && !"800 ml".equals(envase)) {
            throw new IllegalArgumentException("Envase inválido");
        }
        this.envase = envase;
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecio() + recargo() + 500 * (bolas - 1);
    }

    @Override
    public String getTipo() {
        return "Artesanal";
    }

    @Override
    public String mostrarInformacion() {
        return super.mostrarInformacion() + " / " + bolas + " bolas / " + base + " / " + envase;
    }
}
