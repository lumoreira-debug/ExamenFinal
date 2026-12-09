package app;

import controller.MainController;
import dao.ContratanteMySQLDAO;
import dao.OrdenLimpiezaMySQLDAO;
import repository.RutaLimpiaRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        RutaLimpiaRepository repository = new RutaLimpiaRepository(
                new ContratanteMySQLDAO(),
                new OrdenLimpiezaMySQLDAO()
        );
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/view/main-view.fxml")
        );

        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setScene(scene);
        stage.setTitle("Ruta Limpia");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
