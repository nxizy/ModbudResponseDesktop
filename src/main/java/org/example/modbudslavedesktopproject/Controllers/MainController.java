package org.example.modbudslavedesktopproject.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.modbudslavedesktopproject.HelloApplication;

public class MainController {

    @FXML private TextField modeSelected;

    public void initialize() {
        modeSelected.setText("Modo "+ AppContext.getInstance().getManager().getService().whichProtocol() + " selecionado!");
    }

    @FXML
    public void irParaCoilStatus(ActionEvent event){
        try{
            Stage janela = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            janela.close();

            Parent root = FXMLLoader.load(HelloApplication.class.getResource("CoilStatusWindow.fxml"));

            Stage novaJanela = new Stage();
            novaJanela.setScene(new Scene(root));
            novaJanela.setTitle("Modbud - A Modbus Communication Project!");
            novaJanela.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void irParaHoldingRegisters(ActionEvent event){
        try{
            Stage janela = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            janela.close();

            Parent root = FXMLLoader.load(HelloApplication.class.getResource("HoldingRegistersWindow.fxml"));

            Stage novaJanela = new Stage();
            novaJanela.setScene(new Scene(root));
            novaJanela.setTitle("Modbud - A Modbus Communication Project!");
            novaJanela.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
