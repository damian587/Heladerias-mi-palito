package cl.duoc.heladeria.controller;
import cl.duoc.heladeria.*;
import cl.duoc.heladeria.model.*;
import cl.duoc.heladeria.repository.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.stage.*;
import java.util.*;
public class PrincipalController {
    @FXML private TableView<Helado> tabla;
    @FXML private TextField buscar;
    @FXML private Label resumen;
    private final HeladoRepository repo=new HeladoRepository();
    private List<Helado> datos=new ArrayList<>();
    @FXML public void initialize() {
        col("Código",Helado::getCodigo);
        col("Nombre",Helado::getNombre);
        col("Tipo",Helado::getTipo);
        col("Trabajador",h->h.getTrabajador().toString());
        col("Estado",Helado::getEstado);
        col("Precio final",h->"$"+h.calcularPrecioFinal());
        buscar.textProperty().addListener((o,a,b)->filtrar());
        cargar();
    }
    private void col(String titulo,java.util.function.Function<Helado,String> f) {
        TableColumn<Helado,String> c=new TableColumn<>(titulo);
        c.setCellValueFactory(x->new SimpleStringProperty(f.apply(x.getValue())));
        tabla.getColumns().add(c);
    }
    private void filtrar() {
        tabla.setItems(FXCollections.observableArrayList(repo.buscar(buscar.getText(),datos)));
        resumen.setText("Registros: "+datos.size()+" | Máquina: "+cupos("Máquina")+"/30 | Artesanal: "+cupos("Artesanal")+"/30");
    }
    private long cupos(String t) {
        return datos.stream().filter(h->h.getTipo().equals(t)&&!h.getEstado().equals("Descontinuado")).count();
    }
    @FXML private void cargar() {
        try {
            datos=repo.listar();
            filtrar();
        }
        catch(Exception e) {
            error(e);
        }
    }
    @FXML private void nuevo() {
        abrir(null);
    }
    @FXML private void editar() {
        Helado h=tabla.getSelectionModel().getSelectedItem();
        if(h!=null)abrir(h);
        else error(new Exception("Seleccione un helado"));
    }
    private void abrir(Helado h) {
        try {
            FXMLLoader l=new FXMLLoader(App.class.getResource("view/formulario.fxml"));
            Parent root=l.load();
            FormularioController f=l.getController();
            f.preparar(repo,h);
            Stage s=new Stage();
            s.initOwner(tabla.getScene().getWindow());
            s.initModality(Modality.WINDOW_MODAL);
            Scene scene=new Scene(root);
            scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
            s.setScene(scene);
            s.setTitle("Formulario de helado");
            s.showAndWait();
            cargar();
        }
        catch(Exception e) {
            error(e);
        }
    }
    @FXML private void eliminar() {
        Helado h=tabla.getSelectionModel().getSelectedItem();
        if(h==null) {
            error(new Exception("Seleccione un helado"));
            return;
        }
        if(new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar "+h.getCodigo()+"?",ButtonType.YES,ButtonType.NO).showAndWait().orElse(ButtonType.NO)==ButtonType.YES) {
            try {
                repo.eliminar(h.getCodigo());
                cargar();
            }
            catch(Exception e) {
                error(e);
            }
        }
    }
    static void error(Exception e) {
        new Alert(Alert.AlertType.ERROR,e.getMessage()==null?e.toString():e.getMessage()).showAndWait();
    }
}
