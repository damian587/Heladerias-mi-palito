package cl.duoc.heladeria.repository;
import cl.duoc.heladeria.model.*;
import cl.duoc.heladeria.utils.Conexion;
import java.sql.*;
import java.util.*;
public class HeladoRepository {
    public List<Helado> listar() throws SQLException {
        List<Helado> lista=new ArrayList<>();
        try(Connection c=new Conexion().getCone();PreparedStatement s=c.prepareStatement("SELECT h.*,t.nombre tn,t.apellido,t.correo,t.rol FROM helado h JOIN trabajador t ON h.trabajador_id=t.id ORDER BY h.codigo");ResultSet a=s.executeQuery()) {
            while(a.next()) {
                Trabajador t=new Trabajador(a.getInt("trabajador_id"),a.getString("tn"),a.getString("apellido"),a.getString("correo"),a.getString("rol"));
                String k=a.getString("codigo"),n=a.getString("nombre"),z=a.getString("tamano"),e=a.getString("estado"),b=a.getString("sabor");
                int p=a.getInt("precio");
                java.time.LocalDate f=a.getDate("fecha").toLocalDate();
                lista.add(a.getString("tipo").equals("Máquina")?new HeladoMaquina(k,n,p,z,f,e,b,t,a.getString("mezcla"),a.getBoolean("chocolate")):new HeladoArtesanal(k,n,p,z,f,e,b,t,a.getInt("bolas"),a.getString("base"),a.getString("envase")));
            }
        }
        return lista;
    }
    public void guardar(Helado h,boolean editar)throws SQLException {
        if(!editar&&!h.getEstado().equals("Disponible"))throw new IllegalArgumentException("Debe comenzar disponible");
        try(Connection c=new Conexion().getCone()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement lock=c.prepareStatement("SELECT id FROM control_capacidad WHERE id=1 FOR UPDATE");ResultSet rs=lock.executeQuery()) {
                    if(!rs.next())throw new SQLException("Falta control de capacidad");
                }
                if(!h.getEstado().equals("Descontinuado")) {
                    try(PreparedStatement q=c.prepareStatement("SELECT COUNT(*) FROM helado WHERE tipo=? AND estado<>? AND codigo<>?")) {
                        q.setString(1,h.getTipo());
                        q.setString(2,"Descontinuado");
                        q.setString(3,h.getCodigo());
                        try(ResultSet a=q.executeQuery()) {
                            a.next();
                            if(a.getInt(1)>=30)throw new IllegalArgumentException("Capacidad máxima: 30 helados de "+h.getTipo());
                        }
                    }
                }
                String sql=editar?"UPDATE helado SET nombre=?,precio=?,tamano=?,fecha=?,estado=?,sabor=?,trabajador_id=?,tipo=?,mezcla=?,chocolate=?,bolas=?,base=?,envase=? WHERE codigo=?":"INSERT INTO helado(nombre,precio,tamano,fecha,estado,sabor,trabajador_id,tipo,mezcla,chocolate,bolas,base,envase,codigo) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                try(PreparedStatement s=c.prepareStatement(sql)) {
                    s.setString(1,h.getNombre());
                    s.setInt(2,h.getPrecio());
                    s.setString(3,h.getTamano());
                    s.setDate(4,java.sql.Date.valueOf(h.getFecha()));
                    s.setString(5,h.getEstado());
                    s.setString(6,h.getSabor());
                    s.setInt(7,h.getTrabajador().getId());
                    s.setString(8,h.getTipo());
                    for(int i=9;i<=13;i++)s.setNull(i,Types.NULL);
                    if(h instanceof HeladoMaquina m) {
                        s.setString(9,m.getMezcla());
                        s.setBoolean(10,m.isChocolate());
                    }
                    else if(h instanceof HeladoArtesanal a) {
                        s.setInt(11,a.getBolas());
                        s.setString(12,a.getBase());
                        s.setString(13,a.getEnvase());
                    }
                    s.setString(14,h.getCodigo());
                    s.executeUpdate();
                }
                c.commit();
            }
            catch(SQLException|RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }
    public void eliminar(String k)throws SQLException {
        try(Connection c=new Conexion().getCone();PreparedStatement s=c.prepareStatement("DELETE FROM helado WHERE codigo=?")) {
            s.setString(1,k);
            s.executeUpdate();
        }
    }
    private final TrabajadorRepository trabajadores = new TrabajadorRepository();
    public List<Trabajador> trabajadores() throws SQLException {
        return trabajadores.listar();
    }
    public void crearTrabajador(Trabajador t) throws SQLException {
        trabajadores.crear(t);
    }
    public List<Helado> buscar(String texto,List<Helado> lista) {
        String q=texto.toLowerCase(java.util.Locale.ROOT);
        ArrayList<Helado> encontrados = new ArrayList<>();
        for (Helado h : lista) {
            String datos = h.getCodigo() + " " + h.getTrabajador() + " " + h.getTrabajador().getCorreo();
            if (datos.toLowerCase().contains(q)) {
                encontrados.add(h);
            }
        }
        return encontrados;
    }
    public List<Helado> buscar(String texto)throws SQLException {
        return buscar(texto,listar());
    }
}
