package cl.duoc.heladeria.controller;
import cl.duoc.heladeria.model.*;
import cl.duoc.heladeria.repository.*;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.time.*;
import java.time.format.*;
public class FormularioController {
    @FXML private TextField codigo,nombre,precio,sabor;
    @FXML private ComboBox<String> tipo,tamano,estado,mezcla,base,envase;
    @FXML private ComboBox<Integer> bolas;
    @FXML private ComboBox<Trabajador> trabajador;
    @FXML private DatePicker fecha;
    @FXML private CheckBox chocolate;
    @FXML private VBox maquina,artesanal;
    private HeladoRepository repo;
    private boolean editar;
    @FXML private void initialize() {
        tipo.getItems().addAll("Máquina","Artesanal");
        tamano.getItems().addAll("Pequeño","Mediano","Grande");
        estado.getItems().addAll("Disponible","Agotado","Descontinuado");
        mezcla.getItems().addAll("Simple","Aliado");
        base.getItems().addAll("Leche","Agua");
        envase.getItems().addAll("Cono","420 ml","800 ml");
        bolas.getItems().addAll(1,2);
        tipo.setValue("Máquina");
        tamano.setValue("Pequeño");
        estado.setValue("Disponible");
        mezcla.setValue("Simple");
        base.setValue("Leche");
        envase.setValue("Cono");
        bolas.setValue(1);
        fecha.setValue(LocalDate.now());
        DateTimeFormatter fmt=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        fecha.setConverter(new StringConverter<LocalDate>() {
            public String toString(LocalDate d) {
                return d==null?"":fmt.format(d);
            }
            public LocalDate fromString(String s) {
                return LocalDate.parse(s,fmt);
            }
        }
        );
        tipo.valueProperty().addListener((o,a,b)->alternar());
        alternar();
    }
    private void alternar() {
        boolean m="Máquina".equals(tipo.getValue());
        maquina.setDisable(!m);
        maquina.setVisible(m);
        maquina.setManaged(m);
        artesanal.setDisable(m);
        artesanal.setVisible(!m);
        artesanal.setManaged(!m);
    }
    public void preparar(HeladoRepository r,Helado h)throws Exception {
        repo=r;
        trabajador.getItems().setAll(repo.trabajadores());
        editar=h!=null;
        estado.setDisable(!editar);
        if(h!=null) {
            codigo.setText(h.getCodigo());
            codigo.setDisable(true);
            nombre.setText(h.getNombre());
            precio.setText(""+h.getPrecio());
            sabor.setText(h.getSabor());
            tipo.setValue(h.getTipo());
            tamano.setValue(h.getTamano());
            estado.setValue(h.getEstado());
            fecha.setValue(h.getFecha());
            trabajador.setValue(h.getTrabajador());
            if(h instanceof HeladoMaquina m) {
                mezcla.setValue(m.getMezcla());
                chocolate.setSelected(m.isChocolate());
            }
            else if(h instanceof HeladoArtesanal a) {
                bolas.setValue(a.getBolas());
                base.setValue(a.getBase());
                envase.setValue(a.getEnvase());
            }
        }
    }
    @FXML private void guardar() {
        try {
            LocalDate f=fecha.getConverter().fromString(fecha.getEditor().getText());
            int p=Integer.parseInt(precio.getText().trim());
            Helado h=tipo.getValue().equals("Máquina")?new HeladoMaquina(codigo.getText().trim(),nombre.getText().trim(),p,tamano.getValue(),f,estado.getValue(),sabor.getText().trim(),trabajador.getValue(),mezcla.getValue(),chocolate.isSelected()):new HeladoArtesanal(codigo.getText().trim(),nombre.getText().trim(),p,tamano.getValue(),f,estado.getValue(),sabor.getText().trim(),trabajador.getValue(),bolas.getValue(),base.getValue(),envase.getValue());
            repo.guardar(h,editar);
            cerrar();
        }
        catch(Exception e) {
            PrincipalController.error(e);
        }
    }
    @FXML private void cerrar() {
        ((Stage)codigo.getScene().getWindow()).close();
    }
    @FXML private void nuevoTrabajador() {
        Dialog<ButtonType> d=new Dialog<>();
        d.setTitle("Nuevo trabajador ficticio");
        d.getDialogPane().getStylesheets().add(cl.duoc.heladeria.App.class.getResource("view/estilos.css").toExternalForm());
        TextField n=new TextField(),a=new TextField(),c=new TextField();
        ComboBox<String> rol=new ComboBox<>();
        rol.getItems().addAll("Administrador","Cajero");
        rol.setValue("Cajero");
        d.getDialogPane().setContent(new VBox(8,new Label("Nombre"),n,new Label("Apellido"),a,new Label("Correo"),c,new Label("Rol"),rol));
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK) {
            try {
                repo.crearTrabajador(new Trabajador(0,n.getText().trim(),a.getText().trim(),c.getText().trim(),rol.getValue()));
                trabajador.getItems().setAll(repo.trabajadores());
                trabajador.getItems().stream().filter(t->t.getCorreo().equals(c.getText().trim())).findFirst().ifPresent(trabajador::setValue);
            }
            catch(Exception e) {
                PrincipalController.error(e);
            }
        }
    }
}
