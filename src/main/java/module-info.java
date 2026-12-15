module cl.duoc.equipo10.edusocial {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.equipo10.edusocial to javafx.fxml;
    opens cl.duoc.equipo10.edusocial.controller to javafx.fxml;
    exports cl.duoc.equipo10.edusocial;
    exports cl.duoc.equipo10.edusocial.controller;
    exports cl.duoc.equipo10.edusocial.model;
    exports cl.duoc.equipo10.edusocial.dao;
}