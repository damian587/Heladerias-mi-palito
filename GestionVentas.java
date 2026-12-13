package com.mipalito.servicio;
import com.mipalito.infra.Database;import com.mipalito.modelo.*;
import java.sql.*;import java.time.LocalDateTime;import java.util.*;
public class GestionVentas {
 public Venta registrar(Helado h,Trabajador t)throws SQLException{
  if(h.getEstado()!=Estado.DISPONIBLE)throw new IllegalArgumentException("Solo se pueden vender helados disponibles.");
  try(Connection c=Database.getConnection()){
   c.setAutoCommit(false);
   try{
    try(PreparedStatement p=c.prepareStatement("INSERT INTO ventas(codigo_helado,trabajador_id,total) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
     p.setString(1,h.getCodigo());p.setInt(2,t.getId());p.setInt(3,h.calcularPrecioFinal());p.executeUpdate();
     int id;try(ResultSet k=p.getGeneratedKeys()){k.next();id=k.getInt(1);}
     try(PreparedStatement u=c.prepareStatement("UPDATE helados SET estado='AGOTADO' WHERE codigo=? AND estado='DISPONIBLE'")){
      u.setString(1,h.getCodigo());if(u.executeUpdate()!=1)throw new SQLException("El helado ya no está disponible.");
     }
     c.commit();return new Venta(id,h,t,h.calcularPrecioFinal(),LocalDateTime.now());
    }
   }catch(SQLException ex){c.rollback();throw ex;}finally{c.setAutoCommit(true);}
  }
 }
 public List<Venta> obtenerTodas()throws SQLException{
  List<Venta> l=new ArrayList<>();
  String sql="SELECT v.id,v.total,v.fecha,h.codigo,t.id tid,t.nombre,t.apellido,t.correo,t.rol FROM ventas v JOIN helados h ON v.codigo_helado=h.codigo JOIN trabajadores t ON v.trabajador_id=t.id ORDER BY v.id DESC";
  try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
   while(r.next()){
    // Se usa un objeto resumen para mostrar los datos históricos de la venta.
    Trabajador t=new Trabajador(r.getInt("tid"),r.getString("nombre"),r.getString("apellido"),r.getString("correo"),Rol.valueOf(r.getString("rol")));
    Helado h=new HeladoResumen(r.getString("codigo"));
    l.add(new Venta(r.getInt("id"),h,t,r.getInt("total"),r.getTimestamp("fecha").toLocalDateTime()));
   }
  }return l;
 }
 public int totalRecaudado()throws SQLException{try(Connection c=Database.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(SUM(total),0) FROM ventas")){r.next();return r.getInt(1);}}
 private static class HeladoResumen extends Helado {
  HeladoResumen(String codigo){super(codigo,"Registro de venta",0,Tamano.PEQUENO,"-",LocalDateTime.now().toLocalDate(),Estado.AGOTADO);}
  public int calcularPrecioFinal(){return 0;}public String mostrarInformacion(){return getCodigo();}public String getTipo(){return "Histórico";}
 }
}
