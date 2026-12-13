package com.mipalito.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class Helado {
 private final String codigo; private String nombre; private int precioBase;
 private Tamano tamano; private final LocalDate fechaRegistro; private Estado estado; private String sabor;
 protected Helado(String codigo,String nombre,int precioBase,Tamano tamano,String sabor,LocalDate fecha,Estado estado){
  this.codigo=codigo; setNombre(nombre); setPrecioBase(precioBase); this.tamano=tamano; setSabor(sabor);
  this.fechaRegistro=fecha; this.estado=estado;
 }
 public abstract int calcularPrecioFinal();
 public abstract String mostrarInformacion();
 public abstract String getTipo();
 public String getCodigo(){return codigo;} public String getNombre(){return nombre;}
 public int getPrecioBase(){return precioBase;} public Tamano getTamano(){return tamano;}
 public LocalDate getFechaRegistro(){return fechaRegistro;} public Estado getEstado(){return estado;}
 public String getSabor(){return sabor;}
 public void setNombre(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("El nombre es obligatorio.");nombre=v.trim();}
 public void setPrecioBase(int v){if(v<0)throw new IllegalArgumentException("Precio base no puede ser negativo.");precioBase=v;}
 public void setTamano(Tamano v){tamano=v;} public void setEstado(Estado v){estado=v;}
 public void setSabor(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("El sabor es obligatorio.");sabor=v.trim();}
 protected String datosComunes(){return "Código: "+codigo+" | "+nombre+" | Sabor: "+sabor+" | Tamaño: "+tamano+
  " | Precio base: $"+precioBase+" | Precio final: $"+calcularPrecioFinal()+" | Fecha: "+
  fechaRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))+" | Estado: "+estado;}
}
