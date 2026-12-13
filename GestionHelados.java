package com.mipalito.servicio;

import com.mipalito.infra.Database;
import com.mipalito.modelo.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class GestionHelados {
 public static final int MAX_POR_TIPO=100; // La ficha no especifica el máximo exacto.
 public String generarCodigo() throws SQLException {
  try(Connection c=Database.getConnection(); Statement s=c.createStatement();
      ResultSet r=s.executeQuery("SELECT codigo FROM helados ORDER BY codigo DESC LIMIT 1")){
   if(!r.next())return "HEL-0001";
   return String.format("HEL-%04d",Integer.parseInt(r.getString(1).substring(4))+1);
  }
 }
 public void agregar(Helado h) throws SQLException {
  String tipo=h instanceof HeladoMaquina?"MAQUINA":"ARTESANAL";
  try(Connection c=Database.getConnection()){
   try(PreparedStatement q=c.prepareStatement("SELECT COUNT(*) FROM helados WHERE tipo=?")){
    q.setString(1,tipo);try(ResultSet r=q.executeQuery()){r.next();if(r.getInt(1)>=MAX_POR_TIPO)throw new SQLException("Se alcanzó el máximo configurado de "+MAX_POR_TIPO+" por tipo.");}
   }
   c.setAutoCommit(false);
   try{
    try(PreparedStatement p=c.prepareStatement("INSERT INTO helados(codigo,tipo,nombre,precio_base,tamano,fecha_registro,estado,sabor) VALUES(?,?,?,?,?,?,?,?)")){
     p.setString(1,h.getCodigo());p.setString(2,tipo);p.setString(3,h.getNombre());p.setInt(4,h.getPrecioBase());
     p.setString(5,h.getTamano().name());p.setDate(6,java.sql.Date.valueOf(h.getFechaRegistro()));p.setString(7,h.getEstado().name());p.setString(8,h.getSabor());p.executeUpdate();
    }
    if(h instanceof HeladoMaquina m){
     try(PreparedStatement p=c.prepareStatement("INSERT INTO helados_maquina VALUES(?,?,?,?)")){
      p.setString(1,h.getCodigo());p.setString(2,m.getTipoMezcla().name());p.setString(3,m.getSegundoSabor());p.setBoolean(4,m.isBanadoChocolate());p.executeUpdate();
     }
    }else if(h instanceof HeladoArtesanal a){
     try(PreparedStatement p=c.prepareStatement("INSERT INTO helados_artesanales VALUES(?,?,?,?)")){
      p.setString(1,h.getCodigo());p.setInt(2,a.getCantidadBolas());p.setString(3,a.getTipoBase().name());p.setString(4,a.getEnvase().name());p.executeUpdate();
     }
    }
    c.commit();
   }catch(SQLException ex){c.rollback();throw ex;}finally{c.setAutoCommit(true);}
  }
 }
 public List<Helado> obtenerTodos() throws SQLException {
  List<Helado> lista=new ArrayList<>();
  String sql="SELECT h.*, m.tipo_mezcla,m.segundo_sabor,m.banado_chocolate,a.cantidad_bolas,a.tipo_base,a.envase "+
   "FROM helados h LEFT JOIN helados_maquina m ON h.codigo=m.codigo LEFT JOIN helados_artesanales a ON h.codigo=a.codigo ORDER BY h.codigo";
  try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
   while(r.next()){
    String codigo=r.getString("codigo"),tipo=r.getString("tipo");
    Tamano tam=Tamano.valueOf(r.getString("tamano"));Estado est=Estado.valueOf(r.getString("estado"));
    LocalDate fecha=r.getDate("fecha_registro").toLocalDate();
    if("MAQUINA".equals(tipo))lista.add(new HeladoMaquina(codigo,r.getString("nombre"),r.getInt("precio_base"),tam,r.getString("sabor"),
      HeladoMaquina.TipoMezcla.valueOf(r.getString("tipo_mezcla")),r.getString("segundo_sabor"),r.getBoolean("banado_chocolate"),fecha,est));
    else lista.add(new HeladoArtesanal(codigo,r.getString("nombre"),r.getInt("precio_base"),tam,r.getString("sabor"),r.getInt("cantidad_bolas"),
      HeladoArtesanal.TipoBase.valueOf(r.getString("tipo_base")),HeladoArtesanal.Envase.valueOf(r.getString("envase")),fecha,est));
   }
  }return lista;
 }
 public Helado buscar(String codigo) throws SQLException {return obtenerTodos().stream().filter(h->h.getCodigo().equalsIgnoreCase(codigo)).findFirst().orElse(null);}
 public void cambiarEstado(String codigo,Estado estado)throws SQLException{
  try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE helados SET estado=? WHERE codigo=?")){
   p.setString(1,estado.name());p.setString(2,codigo);if(p.executeUpdate()==0)throw new SQLException("Helado no encontrado.");
  }
 }
}
