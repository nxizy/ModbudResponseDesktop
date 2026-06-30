module org.example.modbudslavedesktopproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fazecast.jSerialComm;
    requires static lombok;


    opens org.example.modbudslavedesktopproject to javafx.fxml;
    opens org.example.modbudslavedesktopproject.Controllers to javafx.fxml;
    exports org.example.modbudslavedesktopproject;
}