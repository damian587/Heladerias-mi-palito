package cl.duoc.heladeria;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class App extends Application {
    public void start(Stage s)throws Exception {
        Scene scene=new Scene(FXMLLoader.load(App.class.getResource("view/principal.fxml")),1000,620);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        s.setTitle("Mi Palito | Práctica");
        s.setScene(scene);
        s.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
