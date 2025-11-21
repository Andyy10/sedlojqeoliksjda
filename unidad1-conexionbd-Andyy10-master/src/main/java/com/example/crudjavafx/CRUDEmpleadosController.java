package com.example.crudjavafx;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;

public class CRUDEmpleadosController {
    @FXML
    private TextField idText;
    @FXML
    private TextField nombreText;
    @FXML
    private TextField puestoText;
    @FXML
    private TextField salarioText;

    @FXML
    private TableView<Empleado> tablaEmpleados;
    @FXML
    private TableColumn<Empleado, Integer> columnaId;
    @FXML
    private TableColumn<Empleado, String> columnaNombre;
    @FXML
    private TableColumn<Empleado, String> columnaPuesto;
    @FXML
    private TableColumn<Empleado, Double> columnaSalario;
    @FXML
    private CheckBox callCheckbox;


    private ObservableList<Empleado> empleadoObservableList;

    private ManejadorEmpleadoDB manejadorEmpleadosDB;


    public void initData(String url, String user, String password) {
        manejadorEmpleadosDB = new ManejadorEmpleadoDB(url, user, password);
        empleadoObservableList = FXCollections.observableArrayList(manejadorEmpleadosDB.getEmpleadosPS());
        tablaEmpleados.setItems(empleadoObservableList);
        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarSeleccionado(newSel);
            }
        });

        limpiarForm();
    }

    @FXML
    public void initialize() {
        //manejadorEmpleadosDB = new ManejadorEmpleadoDB("jdbc:mysql://localhost:3306/empresaDS3", "DS3", "ds3");
        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaPuesto.setText("Puesto");    //encabezado
        columnaPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));    //atrubuto que mapea
        columnaSalario.setText("Salario");
        columnaSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));


    }

    @FXML
    private void guardarEmpleado() {
        int idGuardar = Integer.parseInt(idText.getText());
        String nombre = nombreText.getText();
        String puesto = puestoText.getText();
        //double salario = Double.parseDouble(salarioText.getText());
        String salarioString = salarioText.getText();
        if (nombre.isBlank()) {
            mostrarAlerta("Debe ingresar un nombre.", "Error", Alert.AlertType.ERROR);
            nombreText.requestFocus();
            return;
        } else if (puesto.isBlank()) {
            mostrarAlerta("Debe ingresar un puesto.", "Error", Alert.AlertType.ERROR);
            puestoText.requestFocus();
            return;
        }
        double salario;
        try {
            salario = Double.parseDouble(salarioString);
        } catch (NumberFormatException e) {
            mostrarAlerta("El salario debe ser un número valido.", "Error", Alert.AlertType.ERROR);
            salarioText.requestFocus();
            return;
        }
        Empleado empleado = new Empleado(idGuardar, nombre, puesto, salario);
        int resultado;
        if (idGuardar == 0) {
            if (callCheckbox.isSelected()) {
                //todo mandar a llamar el callablestatement
                resultado = manejadorEmpleadosDB.insertarCS(empleado);
            } else {
                resultado = manejadorEmpleadosDB.insertarPS(empleado);

            }
            if (resultado > 0) {   //el insert afectó a 1 o más renglones
                mostrarAlerta("Empleado agregado correctameente.", "Correcto", Alert.AlertType.INFORMATION);
            } else {    //el update no afectó a ningun renglon
                mostrarAlerta("No se pudo agregar el empleado", "Error", Alert.AlertType.ERROR);
            }
        } else {    //significa que se está actualizando un empleado existente
            if (callCheckbox.isSelected()) {
                //todo mandar a llamar el callablestatement
                resultado = 0;
            } else {
                resultado = manejadorEmpleadosDB.actualizar(empleado);
            }
            if (resultado > 0) {     //el update afectó a 1 o más renglones
                mostrarAlerta("Empleado actualizado correctameente.", "Correcto", Alert.AlertType.INFORMATION);
            } else {    //el update no afectó a ningun renglon
                mostrarAlerta("No se pudo actualizar el empleado", "Error", Alert.AlertType.ERROR);
            }
        }
        recargarDatos();
        //metodo para guardar un empleado
    }


    @FXML
    private void filtrarEmpleados() {
        //TODO implementar obtener datos de los textfields
        //empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleadosPorFiltro(null,null,25000));
        double salario = 0;
        if (!salarioText.getText().isEmpty()) {
            salario = Double.parseDouble(salarioText.getText());
        }
        if (callCheckbox.isSelected()) {
            empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleadosPorFiltroCS(nombreText.getText(), puestoText.getText(), salario));
        } else {
            empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleadosPorFiltroPS(nombreText.getText(), puestoText.getText(), salario));
        }
        if (empleadoObservableList.isEmpty()) {
            mostrarAlerta("No se encontraron empleados con los filtros proporcionados", "Aviso", Alert.AlertType.INFORMATION);
            recargarDatos();
        }
    }

    private void recargarTabla() {
        //TODO implementar metodo
        empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleados());
    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        //TODO implementar alertas
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        //obtener la ventana principal para centrar la alerta
        Stage stage = (Stage) tablaEmpleados.getScene().getWindow();
        if (stage != null) {
            alert.initOwner(stage);
        }
        //alert.show();
        alert.showAndWait();
    }

    @FXML
    private void recargarDatos() {
        if (callCheckbox.isSelected()) {
            empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleadosCS());
        } else {
            empleadoObservableList.setAll(manejadorEmpleadosDB.getEmpleadosPS());
        }
        limpiarForm();
    }

    private void limpiarForm() {
        //limpiar el texto de los textField
        idText.setText(String.valueOf(0));
        nombreText.clear();
        puestoText.clear();
        salarioText.clear();

        tablaEmpleados.getSelectionModel().clearSelection();

    }

    @FXML
    private void eliminarEmpleado() {
        Empleado elim = tablaEmpleados.getSelectionModel().getSelectedItem();
        int resultado = manejadorEmpleadosDB.eliminar(elim);
        if (resultado > 0) {   //el insert afectó a 1 o más renglones
            if (callCheckbox.isSelected()) {
                resultado = 0;
            } else {
                manejadorEmpleadosDB.eliminarPS(elim);
            }
            recargarDatos();
            mostrarAlerta("Empleado eliminado correctameente.", "Correcto", Alert.AlertType.INFORMATION);
        } else {    //el update no afectó a ningun renglon
            mostrarAlerta("No se pudo eliminar el empleado", "Error", Alert.AlertType.ERROR);
        }
        /*int idEliminar = Integer.parseInt(idText.getText());
        if (idEliminar != 0){
            if (callCheckbox.isSelected()){
                resultado= 0;
            }
        }*/
        //manejadorEmplados.eliminar(Integer.parseInt(JOptionPane.showInputDialog(null, "Ingrese la ID del empleado que desee eliminar.", "Eliminar Empleado", JOptionPane.QUESTION_MESSAGE)));
        //metodo para eliminar un empleado
    }

    private void cargarSeleccionado(Empleado empleado) {
        idText.setText(String.valueOf(String.valueOf(empleado.getId())));
        nombreText.setText(empleado.getNombre());
        puestoText.setText(empleado.getPuesto());
        salarioText.setText(String.valueOf(empleado.getSalario()));
    }

    @FXML
    private void probarConexion() {
        //manejadorEmpleadosDB = new ManejadorEmpleadoDB("jdbc:mysql://localhost:3306/empresaDS3", "DS3", "ds3");
        Connection connection = manejadorEmpleadosDB.abrirConexion();
        if (connection != null) {
            mostrarAlerta("Se realizo la conexión", "CONEXION REALIZADA", Alert.AlertType.CONFIRMATION);
            manejadorEmpleadosDB.cerrarConexion(connection);
        } else {
            mostrarAlerta("No se pudo conectar a la base de datos", "Error", Alert.AlertType.ERROR);
        }

    }

    @FXML
    private void abrirSubVentana() {
/*        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CRUDEmpleadosApp.class.getResource("login-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 320, 240);

            //Crear la subventana
            Stage subStage = new Stage();
            subStage.setTitle("Subventana");
            subStage.setScene(scene);
            subStage.initOwner(tablaEmpleados.getScene().getWindow());
            subStage.initModality(Modality.WINDOW_MODAL);   //bloquea la ventana principal
            subStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudo abrir la subventana", "Error", Alert.AlertType.ERROR);
        }*/
    }

    @FXML
    private void contarEmpleados() {
        String puesto = "Dev";
        int total = manejadorEmpleadosDB.contarEmpleadosPorPuestoCS(puesto);
        System.out.println("Total de empleados en el puesto " + puesto + ": " + total);
    }

    @FXML
    private void aumentarPuesto() {
        //concatenar
        String puesto = "Dev";
        String nuevo = manejadorEmpleadosDB.aumentarPuestoCS(puesto, "Senior");
        System.out.println("Nuevo puesto: " + nuevo);
    }

    @FXML
    private void contarComboBox() {
        // Crear alerta para seleccionar el puesto
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Contar empleados por puesto");
        alerta.setHeaderText("Selecciona el puesto que deseas contar:");

        // Crear ComboBox con los puestos disponibles desde la BD
        ComboBox<String> comboPuestos = new ComboBox<>();
        comboPuestos.getItems().addAll(manejadorEmpleadosDB.obtenerPuestos());
        comboPuestos.setPromptText("Selecciona un puesto");

        alerta.getDialogPane().setContent(comboPuestos);

        // Centrar la alerta respecto a la ventana principal
        Stage stage = (Stage) tablaEmpleados.getScene().getWindow();
        if (stage != null) {
            alerta.initOwner(stage);
        }

        // Mostrar alerta y esperar respuesta del usuario
        alerta.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                String puestoSeleccionado = comboPuestos.getValue();

                if (puestoSeleccionado == null || puestoSeleccionado.isEmpty()) {
                    mostrarAlerta("Debes seleccionar un puesto.", "Advertencia", Alert.AlertType.WARNING);
                    return;
                }

                // Usar el procedimiento almacenado con CallableStatement
                int total = manejadorEmpleadosDB.contarEmpleadosPorPuestoCS(puestoSeleccionado);

                mostrarAlerta("Hay " + total + " empleados con el puesto '" + puestoSeleccionado + "'.",
                        "Resultado del conteo", Alert.AlertType.INFORMATION);
            }
        });
    }
}
