package com.mipalito.modelo;
import java.time.LocalDate;
public class HeladoArtesanal extends Helado {
 public enum TipoBase { LECHE, AGUA }
 public enum Envase { ML_420("420 ml"), ML_800("800 ml"); private final String texto; Envase(String t){texto=t;} @Override public String toString(){return texto;} }
 private final int cantidadBolas; private final TipoBase tipoBase; private final Envase envase;
 public HeladoArtesanal(String c,String n,int p,Tamano t,String s,int bolas,TipoBase base,Envase envase){
  this(c,n,p,t,s,bolas,base,envase,LocalDate.now(),Estado.DISPONIBLE);
 }
 public HeladoArtesanal(String c,String n,int p,Tamano t,String s,int bolas,TipoBase base,Envase envase,LocalDate f,Estado e){
  super(c,n,p,t,s,f,e); if(bolas<1||bolas>2)throw new IllegalArgumentException("Las bolas deben ser 1 o 2.");
  cantidadBolas=bolas;tipoBase=base;this.envase=envase;
 }
 @Override public int calcularPrecioFinal(){return getPrecioBase()+getTamano().getRecargo()+500*(cantidadBolas-1);}
 @Override public String mostrarInformacion(){return datosComunes()+" | Bolas: "+cantidadBolas+" | Base: "+tipoBase+" | Envase: "+envase;}
 @Override public String getTipo(){return "Artesanal";}
 public int getCantidadBolas(){return cantidadBolas;} public TipoBase getTipoBase(){return tipoBase;} public Envase getEnvase(){return envase;}
}
