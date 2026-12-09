package cl.duocuc.fotolumen;

import cl.duocuc.fotolumen.controller.MainController;
import cl.duocuc.fotolumen.dao.ClienteMySqlDAO;
import cl.duocuc.fotolumen.dao.ReservaFotoMySqlDAO;
import cl.duocuc.fotolumen.repository.ReservaFotoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        ReservaFotoRepository repo = new ReservaFotoRepository(new ReservaFotoMySqlDAO(), new ClienteMySqlDAO());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duocuc/fotolumen/main-view.fxml"));
        loader.setControllerFactory(c-> new MainController(repo));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setTitle("FotoLumen - Gestion de Solicitudes");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}