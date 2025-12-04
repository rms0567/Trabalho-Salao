package tela.main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        
        // Carrega a tela de login
        Parent loginRoot = FXMLLoader.load(getClass().getResource("/telas/view/TelaLogin.fxml"));
        
        // Cria a cena com a tela de login
        Scene scene = new Scene(loginRoot, 800, 800);

        primaryStage.setTitle("Salão Beleza Única - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false); // Tela de login não redimensionável
        primaryStage.show();
        
        // Aplica o CSS
        scene.getStylesheets().add(getClass().getResource("/globalStyle/style.css").toExternalForm());
    }

    public static void main(String[] args) {
        launch(args);
    }
}