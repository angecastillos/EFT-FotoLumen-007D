module cl.duocuc.fotolumen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens cl.duocuc.fotolumen to javafx.fxml;
    exports cl.duocuc.fotolumen;
}