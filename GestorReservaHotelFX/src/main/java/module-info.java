module cl.duoc.gestor.reservahotel {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.gestor.reservahotel to javafx.fxml;
    opens cl.duoc.gestor.reservahotel.controller to javafx.fxml;
    opens cl.duoc.gestor.reservahotel.model to javafx.base;

    exports cl.duoc.gestor.reservahotel;
    exports cl.duoc.gestor.reservahotel.controller;
    exports cl.duoc.gestor.reservahotel.model;
    exports cl.duoc.gestor.reservahotel.db;
    exports cl.duoc.gestor.reservahotel.exception;
    exports cl.duoc.gestor.reservahotel.dao;
    exports cl.duoc.gestor.reservahotel.repository;
}