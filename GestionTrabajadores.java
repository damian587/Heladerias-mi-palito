package com.mipalito.servicio;
import com.mipalito.infra.Database;
import com.mipalito.modelo.*;
import java.sql.*;import java.util.*;
public class GestionTrabajadores {
 public Trabajador agregar(String n,String a,String correo,Rol rol)throws SQLException{
  if(n.isBlank()||a.isBlank()||correo.isBlank()||!correo.contains("@"))throw new IllegalArgumentException("Completa los datos e ingresa un correo válido.");
  try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO trabajadores(nombre,apellido,correo,rol) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
   p.setString(1,n.trim());p.setString(2,a.trim());p.setString(3,correo.trim());p.setString(4,rol.name());p.executeUpdate();
   try(ResultSet k=p.getGeneratedKeys()){k.next();return new Trabajador(k.getInt(1),n,a,correo,rol);}
  }catch(SQLIntegrityConstraintViolationException e){throw new IllegalArgumentException("Ese correo ya está registrado.");}
 }
 public List<Trabajador> obtenerTodos()throws SQLException{
  List<Trabajador> l=new ArrayList<>();
  try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM trabajadores ORDER BY id");ResultSet r=p.executeQuery()){
   while(r.next())l.add(new Trabajador(r.getInt("id"),r.getString("nombre"),r.getString("apellido"),r.getString("correo"),Rol.valueOf(r.getString("rol"))));
  }return l;
 }
}
