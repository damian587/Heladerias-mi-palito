package com.mipalito.modelo;
import java.time.LocalDateTime;
public class Venta {
 private final int id; private final Helado helado; private final Trabajador trabajador; private final int total; private final LocalDateTime fecha;
 public Venta(int id,Helado h,Trabajador t,int total,LocalDateTime f){this.id=id;helado=h;trabajador=t;this.total=total;fecha=f;}
 public int getId(){return id;} public Helado getHelado(){return helado;} public Trabajador getTrabajador(){return trabajador;}
 public int getTotal(){return total;} public LocalDateTime getFecha(){return fecha;}
 public String getFechaTexto(){return fecha.toString().replace('T',' ').substring(0,16);}
}
