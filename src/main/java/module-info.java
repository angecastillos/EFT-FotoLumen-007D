module cl.duocuc.fotolumen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duocuc.fotolumen to javafx.fxml;
    opens cl.duocuc.fotolumen.controller to javafx.fxml;
    opens cl.duocuc.fotolumen.modelo to javafx.base;

    exports cl.duocuc.fotolumen;
    exports cl.duocuc.fotolumen.controller;
    exports cl.duocuc.fotolumen.modelo;
}