package com.mipalito.modelo;
public enum Estado {
 DISPONIBLE("Disponible"), AGOTADO("Agotado"), DESCONTINUADO("Descontinuado");
 private final String etiqueta; Estado(String e){etiqueta=e;}
 @Override public String toString(){return etiqueta;}
}
