package com.mipalito.modelo;
import java.time.LocalDate;
public class HeladoMaquina extends Helado {
 public enum TipoMezcla { SIMPLE, ALIADO }
 private final TipoMezcla tipoMezcla; private final String segundoSabor; private final boolean banadoChocolate;
 public HeladoMaquina(String c,String n,int p,Tamano t,String s,TipoMezcla m,String s2,boolean b){
  this(c,n,p,t,s,m,s2,b,LocalDate.now(),Estado.DISPONIBLE);
 }
 public HeladoMaquina(String c,String n,int p,Tamano t,String s,TipoMezcla m,String s2,boolean b,LocalDate f,Estado e){
  super(c,n,p,t,s,f,e); tipoMezcla=m; segundoSabor=s2==null?"":s2.trim(); banadoChocolate=b;
  if(m==TipoMezcla.ALIADO&&segundoSabor.isBlank())throw new IllegalArgumentException("La mezcla aliada requiere segundo sabor.");
 }
 @Override public int calcularPrecioFinal(){return getPrecioBase()+getTamano().getRecargo()+(tipoMezcla==TipoMezcla.ALIADO?200:0);}
 @Override public String mostrarInformacion(){return datosComunes()+" | Mezcla: "+tipoMezcla+" | Segundo sabor: "+segundoSabor+" | Bañado: "+(banadoChocolate?"Sí":"No");}
 @Override public String getTipo(){return "Máquina";}
 public TipoMezcla getTipoMezcla(){return tipoMezcla;} public String getSegundoSabor(){return segundoSabor;} public boolean isBanadoChocolate(){return banadoChocolate;}
}
