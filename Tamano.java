package com.mipalito.modelo;
public enum Tamano {
 PEQUENO("Pequeño",0), MEDIANO("Mediano",500), GRANDE("Grande",1000);
 private final String etiqueta; private final int recargo;
 Tamano(String e,int r){etiqueta=e;recargo=r;}
 public int getRecargo(){return recargo;}
 @Override public String toString(){return etiqueta;}
}
