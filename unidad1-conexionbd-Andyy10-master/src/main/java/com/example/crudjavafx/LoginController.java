package com.example.crudjavafx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private TextField userText;
    @FXML
    private PasswordField passwordText;
    @FXML
    private TextField urlText;

    @FXML
    protected void ingresar(){
        try {

            ManejadorEmpleadoDB test = new ManejadorEmpleadoDB(urlText.getText(), userText.getText(), passwordText.getText());

            if (!test.probarConexion()){
                //no hubo conexión
                mostrarAlerta("No se pudo conectar a la base de datos. Verifica la red o datos de conexión","Error de conexión", Alert.AlertType.ERROR);
                return; //termina el metodo y no inicializa la ventana
            }

            FXMLLoader fxmlLoader = new FXMLLoader(CRUDEmpleadosApp.class.getResource("CRUDEmpleados-view.fxml"));
            Scene mainScene = new Scene(fxmlLoader.load(), 600, 600);

            CRUDEmpleadosController mainController = fxmlLoader.getController();
            mainController.initData("jdbc:mysql://localhost:3306/empresaDS3", "DS3", "ds3");

            //Crear la subventana
            Stage mainStage = new Stage();
            mainStage.setTitle("Aplicación CRUD Empleados JavaFX con JDBC");
            mainStage.getIcons().add(new Image(getClass().getResourceAsStream("icono.png")));
            mainStage.setScene(mainScene);
            mainStage.setOnCloseRequest(windowEvent -> {
                primaryStage.show();
            });

            mainStage.setX(primaryStage.getX());
            mainStage.setY(primaryStage.getY());

            //mainStage.initOwner(primaryStage);
            //mainStage.initModality(Modality.WINDOW_MODAL);   //bloquea la ventana principal
            //bloquea la ventana principal
            mainStage.show();
            //primaryStage.hide();    //oculta el login
        } catch (IOException e) {
            e.printStackTrace();
            //mostrarAlerta("No se pudo abrir la subventana", "Error", Alert.AlertType.ERROR);
        }
    }
    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        //TODO implementar alertas
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        //obtener la ventana principal para centrar la alerta
        Stage stage = primaryStage;
        if (stage != null) {
            alert.initOwner(stage);
        }
        //alert.show();
        alert.showAndWait();
    }

}