package com.mipalito;

import com.mipalito.infra.Database;
import com.mipalito.modelo.*;
import com.mipalito.servicio.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.Function;

public class Main extends Application {
 private final GestionHelados helados=new GestionHelados();
 private final GestionTrabajadores trabajadores=new GestionTrabajadores();
 private final GestionVentas ventas=new GestionVentas();
 private final NumberFormat money=NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
 private TableView<Helado> th; private TableView<Trabajador> tt; private TableView<Venta> tv; private Label resumen;

 @Override public void start(Stage stage){
  try{Database.probarConexion();}catch(SQLException e){mostrarError("No se pudo conectar a MySQL. Inicia MySQL en XAMPP e importa database/heladeria_mi_palito.sql.\n\nDetalle: "+e.getMessage());}
  BorderPane root=new BorderPane();root.getStyleClass().add("root-pane");
  VBox head=new VBox(5);head.getStyleClass().add("header");
  Label title=new Label("🍦 Heladería Mi Palito");title.getStyleClass().add("main-title");
  Label sub=new Label("Sistema de administración y ventas conectado a MySQL");sub.getStyleClass().add("subtitle");head.getChildren().addAll(title,sub);root.setTop(head);
  TabPane tabs=new TabPane();tabs.getTabs().addAll(tab("Inicio",inicio()),tab("Helados",panelHelados()),tab("Trabajadores",panelTrabajadores()),tab("Ventas",panelVentas()));root.setCenter(tabs);
  Scene scene=new Scene(root,1100,700);scene.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
  stage.setTitle("Heladería Mi Palito");stage.setMinWidth(900);stage.setMinHeight(600);stage.setScene(scene);stage.show();actualizar();
 }
 private Tab tab(String n,javafx.scene.Node node){Tab t=new Tab(n,node);t.setClosable(false);return t;}
 private VBox inicio(){
  VBox b=new VBox(18);b.setPadding(new Insets(28));Label t=new Label("¡Bienvenido a Mi Palito!");t.getStyleClass().add("section-title");
  Label d=new Label("Los registros se guardan en MySQL y permanecen después de cerrar la aplicación.");d.getStyleClass().add("muted");
  resumen=new Label("Cargando resumen...");resumen.getStyleClass().add("notice");b.getChildren().addAll(t,d,resumen);return b;
 }
 private VBox panelHelados(){
  VBox b=new VBox(12);b.setPadding(new Insets(20));Label title=new Label("Gestión de helados");title.getStyleClass().add("section-title");
  th=new TableView<>();th.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
  th.getColumns().add(col("Código",Helado::getCodigo));th.getColumns().add(col("Tipo",Helado::getTipo));th.getColumns().add(col("Nombre",Helado::getNombre));
  th.getColumns().add(col("Sabor",Helado::getSabor));th.getColumns().add(col("Tamaño",h->h.getTamano().toString()));
  th.getColumns().add(col("Precio final",h->money.format(h.calcularPrecioFinal())));th.getColumns().add(col("Estado",h->h.getEstado().toString()));
  Button m=btn("＋ Helado de máquina",true);m.setOnAction(e->dialogoMaquina());
  Button a=btn("＋ Helado artesanal",false);a.setOnAction(e->dialogoArtesanal());
  Button s=btn("Cambiar estado",false);s.setOnAction(e->cambiarEstado());
  Button q=btn("Buscar código",false);q.setOnAction(e->buscar());
  b.getChildren().addAll(title,new HBox(9,m,a,s,q),th);VBox.setVgrow(th,Priority.ALWAYS);return b;
 }
 private VBox panelTrabajadores(){
  VBox b=new VBox(12);b.setPadding(new Insets(20));Label title=new Label("Trabajadores");title.getStyleClass().add("section-title");
  tt=new TableView<>();tt.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
  tt.getColumns().add(col("ID",t->""+t.getId()));tt.getColumns().add(col("Nombre",Trabajador::getNombre));tt.getColumns().add(col("Apellido",Trabajador::getApellido));
  tt.getColumns().add(col("Correo",Trabajador::getCorreo));tt.getColumns().add(col("Rol",t->t.getRol().toString()));
  Button add=btn("＋ Agregar trabajador",true);add.setOnAction(e->dialogoTrabajador());b.getChildren().addAll(title,add,tt);VBox.setVgrow(tt,Priority.ALWAYS);return b;
 }
 private VBox panelVentas(){
  VBox b=new VBox(12);b.setPadding(new Insets(20));Label title=new Label("Registro de ventas");title.getStyleClass().add("section-title");
  ComboBox<Helado> ch=new ComboBox<>();ch.setPromptText("Helado disponible");ch.setPrefWidth(310);
  ComboBox<Trabajador> ct=new ComboBox<>();ct.setPromptText("Trabajador");ct.setPrefWidth(230);
  Button sell=btn("Registrar venta",true);sell.setOnAction(e->{
   try{if(ch.getValue()==null||ct.getValue()==null)throw new IllegalArgumentException("Selecciona helado y trabajador.");
    ventas.registrar(ch.getValue(),ct.getValue());info("Venta registrada","La venta se guardó en MySQL.");actualizar();ch.setItems(FXCollections.observableArrayList(helados.obtenerTodos().stream().filter(h->h.getEstado()==Estado.DISPONIBLE).toList()));
   }catch(Exception ex){mostrarError(ex.getMessage());}
  });
  tv=new TableView<>();tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
  tv.getColumns().add(col("N°",v->""+v.getId()));tv.getColumns().add(col("Fecha",Venta::getFechaTexto));
  tv.getColumns().add(col("Código helado",v->v.getHelado().getCodigo()));tv.getColumns().add(col("Trabajador",v->v.getTrabajador().getNombreCompleto()));
  tv.getColumns().add(col("Total",v->money.format(v.getTotal())));
  b.getChildren().addAll(title,new HBox(10,ch,ct,sell),tv,new Label("Al vender, el helado cambia a estado Agotado."));VBox.setVgrow(tv,Priority.ALWAYS);
  ch.setItems(FXCollections.observableArrayList(disponibles()));ct.setItems(FXCollections.observableArrayList(listaTrabajadores()));return b;
 }
 private Button btn(String text,boolean primary){Button b=new Button(text);b.getStyleClass().add(primary?"primary-button":"secondary-button");return b;}
 private <T> TableColumn<T,String> col(String title,Function<T,String> f){TableColumn<T,String> c=new TableColumn<>(title);c.setCellValueFactory(x->new javafx.beans.property.SimpleStringProperty(f.apply(x.getValue())));return c;}
 private void dialogoMaquina(){
  Dialog<ButtonType>d=dialog("Registrar helado de máquina");GridPane g=grid();
  TextField n=field("Nombre"),p=field("Precio base"),s1=field("Sabor principal"),s2=field("Segundo sabor si es aliado");
  ComboBox<Tamano>tam=combo(Tamano.values(),Tamano.PEQUENO);
  ComboBox<HeladoMaquina.TipoMezcla>mix=combo(HeladoMaquina.TipoMezcla.values(),HeladoMaquina.TipoMezcla.SIMPLE);CheckBox choc=new CheckBox("Bañado en chocolate");
  row(g,0,"Nombre",n);row(g,1,"Precio base ($)",p);row(g,2,"Tamaño",tam);row(g,3,"Sabor principal",s1);row(g,4,"Mezcla",mix);row(g,5,"Segundo sabor",s2);row(g,6,"Extra",choc);d.getDialogPane().setContent(g);
  if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)try{
   helados.agregar(new HeladoMaquina(helados.generarCodigo(),n.getText(),integer(p.getText()),tam.getValue(),s1.getText(),mix.getValue(),s2.getText(),choc.isSelected()));actualizar();
  }catch(Exception ex){mostrarError(ex.getMessage());}
 }
 private void dialogoArtesanal(){
  Dialog<ButtonType>d=dialog("Registrar helado artesanal");GridPane g=grid();
  TextField n=field("Nombre"),p=field("Precio base"),s=field("Sabor");ComboBox<Tamano>tam=combo(Tamano.values(),Tamano.PEQUENO);
  ComboBox<Integer>balls=combo(new Integer[]{1,2},1);ComboBox<HeladoArtesanal.TipoBase>base=combo(HeladoArtesanal.TipoBase.values(),HeladoArtesanal.TipoBase.LECHE);
  ComboBox<HeladoArtesanal.Envase>env=combo(HeladoArtesanal.Envase.values(),HeladoArtesanal.Envase.ML_420);
  row(g,0,"Nombre",n);row(g,1,"Precio base ($)",p);row(g,2,"Tamaño comercial",tam);row(g,3,"Sabor",s);row(g,4,"Cantidad de bolas",balls);row(g,5,"Tipo de base",base);row(g,6,"Envase",env);d.getDialogPane().setContent(g);
  if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)try{
   helados.agregar(new HeladoArtesanal(helados.generarCodigo(),n.getText(),integer(p.getText()),tam.getValue(),s.getText(),balls.getValue(),base.getValue(),env.getValue()));actualizar();
  }catch(Exception ex){mostrarError(ex.getMessage());}
 }
 private void dialogoTrabajador(){
  Dialog<ButtonType>d=dialog("Agregar trabajador");GridPane g=grid();TextField n=field("Nombre"),a=field("Apellido"),c=field("correo@ejemplo.cl");
  ComboBox<Rol>r=combo(Rol.values(),Rol.CAJERO);row(g,0,"Nombre",n);row(g,1,"Apellido",a);row(g,2,"Correo",c);row(g,3,"Rol",r);d.getDialogPane().setContent(g);
  if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)try{trabajadores.agregar(n.getText(),a.getText(),c.getText(),r.getValue());actualizar();}catch(Exception ex){mostrarError(ex.getMessage());}
 }
 private void cambiarEstado(){
  Helado h=th.getSelectionModel().getSelectedItem();if(h==null){mostrarError("Selecciona un helado.");return;}
  ChoiceDialog<Estado>d=new ChoiceDialog<>(h.getEstado(),Estado.values());d.setTitle("Estado");d.setHeaderText(h.getCodigo());d.setContentText("Nuevo estado:");
  d.showAndWait().ifPresent(e->{try{helados.cambiarEstado(h.getCodigo(),e);actualizar();}catch(Exception ex){mostrarError(ex.getMessage());}});
 }
 private void buscar(){
  TextInputDialog d=new TextInputDialog();d.setTitle("Buscar helado");d.setHeaderText("Buscar por código HEL-0001");d.showAndWait().ifPresent(c->{
   try{Helado h=helados.buscar(c.trim());if(h==null)mostrarError("No se encontró el código.");else info("Helado encontrado",h.mostrarInformacion());}catch(Exception ex){mostrarError(ex.getMessage());}
  });
 }
 private Dialog<ButtonType> dialog(String title){Dialog<ButtonType>d=new Dialog<>();d.setTitle(title);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);return d;}
 private GridPane grid(){GridPane g=new GridPane();g.setHgap(12);g.setVgap(11);g.setPadding(new Insets(18));return g;}
 private TextField field(String p){TextField f=new TextField();f.setPromptText(p);f.setPrefWidth(250);return f;}
 private <T> ComboBox<T> combo(T[] values,T initial){ComboBox<T>c=new ComboBox<>(FXCollections.observableArrayList(values));c.setValue(initial);c.setPrefWidth(250);return c;}
 private void row(GridPane g,int i,String label,Control c){g.add(new Label(label),0,i);g.add(c,1,i);}
 private int integer(String s){try{int n=Integer.parseInt(s.trim());if(n<0)throw new NumberFormatException();return n;}catch(Exception e){throw new IllegalArgumentException("El precio debe ser un entero igual o mayor que cero.");}}
 private List<Helado> disponibles(){try{return helados.obtenerTodos().stream().filter(h->h.getEstado()==Estado.DISPONIBLE).toList();}catch(Exception e){return List.of();}}
 private List<Trabajador> listaTrabajadores(){try{return trabajadores.obtenerTodos();}catch(Exception e){return List.of();}}
 private void actualizar(){
  try{
   if(th!=null)th.setItems(FXCollections.observableArrayList(helados.obtenerTodos()));
   if(tt!=null)tt.setItems(FXCollections.observableArrayList(trabajadores.obtenerTodos()));
   if(tv!=null)tv.setItems(FXCollections.observableArrayList(ventas.obtenerTodas()));
   if(resumen!=null)resumen.setText("Helados registrados: "+helados.obtenerTodos().size()+"   |   Trabajadores: "+trabajadores.obtenerTodos().size()+
    "   |   Ventas: "+ventas.obtenerTodas().size()+"   |   Total recaudado: "+money.format(ventas.totalRecaudado()));
  }catch(Exception e){mostrarError("No se pudieron cargar los datos: "+e.getMessage());}
 }
 private void info(String t,String m){Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(t);a.setHeaderText(null);a.setContentText(m);a.showAndWait();}
 private void mostrarError(String m){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle("Error");a.setHeaderText("No se pudo completar la operación");a.setContentText(m==null?"Error desconocido":m);a.showAndWait();}
 public static void main(String[]args){launch(args);}
}
