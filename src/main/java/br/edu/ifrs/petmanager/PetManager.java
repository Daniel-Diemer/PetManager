package br.edu.ifrs.petmanager;

import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PetManager extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/principal.fxml")
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("PetManager - Sistema de Gestão");

        stage.setMinWidth(900);
        stage.setMinHeight(600);

        stage.setScene(scene);

        stage.show();
    }

    @Override
    public void stop() {

        JPAUtil.fechar();
    }

    public static void main(String[] args) {

        launch(args);
    }
}