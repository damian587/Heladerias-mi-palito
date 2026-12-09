package cl.duoc.heladeria.model;

import java.time.LocalDate;

public class HeladoMaquina extends Helado {
    private String mezcla;
    private boolean chocolate;

    public HeladoMaquina() {
    }

    public HeladoMaquina(String codigo, String nombre, int precio, String tamano, LocalDate fecha, String estado, String sabor, Trabajador trabajador, String mezcla, boolean chocolate) {
        super(codigo, nombre, precio, tamano, fecha, estado, sabor, trabajador);
        setMezcla(mezcla);
        setChocolate(chocolate);
        String[] sabores = sabor.split("/", -1);
        int cantidad = 1;
        if (mezcla.equals("Aliado")) {
            cantidad = 2;
        }
        if (sabores.length != cantidad) {
            throw new IllegalArgumentException("Separe dos sabores con / para aliado");
        }
        for (String s : sabores) {
            if (s.trim().isEmpty()) {
                throw new IllegalArgumentException("Ingrese cada sabor");
            }
        }
    }

    public String getMezcla() {
        return mezcla;
    }

    public void setMezcla(String mezcla) {
        if (!"Simple".equals(mezcla) && !"Aliado".equals(mezcla)) {
            throw new IllegalArgumentException("Mezcla inválida");
        }
        this.mezcla = mezcla;
    }

    public boolean isChocolate() {
        return chocolate;
    }

    public void setChocolate(boolean chocolate) {
        this.chocolate = chocolate;
    }

    @Override
    public int calcularPrecioFinal() {
        int total = getPrecio() + recargo();
        if (mezcla.equals("Aliado")) {
            total = total + 200;
        }
        return total;
    }

    @Override
    public String getTipo() {
        return "Máquina";
    }

    @Override
    public String mostrarInformacion() {
        return super.mostrarInformacion() + " / " + mezcla + " / chocolate: " + chocolate;
    }
}
