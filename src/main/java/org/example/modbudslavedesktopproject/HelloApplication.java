package org.example.modbudslavedesktopproject;

import com.fazecast.jSerialComm.SerialPort;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.modbudslavedesktopproject.Services.SlaveRuntimeService;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("MainWindow.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 720);
        stage.setTitle("Modbud - A Modbus Communication Project!");
        stage.setScene(scene);
        stage.show();

        SerialPort port = SerialPort.getCommPort("COM5");
        if(!port.openPort()){
            throw new IllegalStateException(
                    "Não foi possível conectar a porta COM5. Mude a porta no arquivo HelloApplication.java caso a porta serial esteja em outro endereço COM."
            );
        }
        port.openPort();
        SlaveRuntimeService.start(port);
    }
}
