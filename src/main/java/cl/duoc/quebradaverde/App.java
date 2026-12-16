package cl.duoc.quebradaverde;

import cl.duoc.quebradaverde.dao.ActividadOracleDAO;
import cl.duoc.quebradaverde.dao.EstablecimientoOracleDAO;
import cl.duoc.quebradaverde.repository.ActividadRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    public static final String CSS = App.class.getResource("css/estilos.css").toExternalForm();

    public static ActividadRepository crearRepository() {
        return new ActividadRepository(new ActividadOracleDAO(), new EstablecimientoOracleDAO());
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("vista/principal.fxml"));
        Parent raiz = loader.load();
        Scene escena = new Scene(raiz, 1000, 620);
        escena.getStylesheets().add(CSS);
        stage.setTitle("Quebrada Verde - Actividades ambientales");
        stage.setScene(escena);
        stage.setMinWidth(860);
        stage.setMinHeight(500);
        stage.show();
    }
}
