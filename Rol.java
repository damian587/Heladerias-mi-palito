package com.mipalito.modelo;
public enum Rol {
 ADMINISTRADOR("Administrador"), CAJERO("Cajero");
 private final String etiqueta; Rol(String e){etiqueta=e;}
 @Override public String toString(){return etiqueta;}
}
