module cl.duoc.equipo10.edusocial {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;

    opens cl.duoc.equipo10.edusocial to javafx.fxml;
    exports cl.duoc.equipo10.edusocial;
}