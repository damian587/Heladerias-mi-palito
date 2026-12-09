package cl.duoc.heladeria.repository;
import cl.duoc.heladeria.model.*;
import cl.duoc.heladeria.utils.Conexion;
import java.sql.*;
import java.util.*;
public class TrabajadorRepository {
    public List<Trabajador> listar()throws SQLException {
        List<Trabajador> l=new ArrayList<>();
        try(Connection c=new Conexion().getCone();PreparedStatement s=c.prepareStatement("SELECT * FROM trabajador ORDER BY nombre");ResultSet a=s.executeQuery()) {
            while(a.next())l.add(new Trabajador(a.getInt("id"),a.getString("nombre"),a.getString("apellido"),a.getString("correo"),a.getString("rol")));
        }
        return l;
    }
    public void crear(Trabajador t)throws SQLException {
        try(Connection c=new Conexion().getCone();PreparedStatement s=c.prepareStatement("INSERT INTO trabajador(nombre,apellido,correo,rol) VALUES(?,?,?,?)")) {
            s.setString(1,t.getNombre());
            s.setString(2,t.getApellido());
            s.setString(3,t.getCorreo());
            s.setString(4,t.getRol());
            s.executeUpdate();
        }
    }
}
