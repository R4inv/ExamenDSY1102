package app;

import controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main-view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/view/sellocraft.css").toExternalForm());
        stage.setTitle("SelloCraft - Gestión de Sellos");
        stage.setScene(scene);
        stage.show();

        MainController controller = loader.getController();
        controller.setRepository(Configuracion.crearRepositorio());
    }


    public static void main(String[] args) {
        launch(args);
    }
}
