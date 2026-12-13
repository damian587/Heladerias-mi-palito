package com.mipalito.modelo;
public class Trabajador {
 private final int id; private final String nombre,apellido,correo; private final Rol rol;
 public Trabajador(int id,String n,String a,String c,Rol r){this.id=id;nombre=n;apellido=a;correo=c;rol=r;}
 public int getId(){return id;} public String getNombre(){return nombre;} public String getApellido(){return apellido;}
 public String getCorreo(){return correo;} public Rol getRol(){return rol;} public String getNombreCompleto(){return nombre+" "+apellido;}
 @Override public String toString(){return getNombreCompleto()+" ("+rol+")";}
}
