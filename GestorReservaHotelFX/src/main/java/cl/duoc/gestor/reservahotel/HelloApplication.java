package cl.duoc.gestor.reservahotel;

import cl.duoc.gestor.reservahotel.db.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseConnection.inicializarBaseDatos();

        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/cl/duoc/gestor/reservahotel/reserva-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 760, 520);
        stage.setTitle("Gestor de Reservas de Hotel");
        stage.setScene(scene);
        stage.show();
    }
}
