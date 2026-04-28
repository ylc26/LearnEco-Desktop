module com.example.learnecofx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.apache.pdfbox;
    requires org.slf4j;
    requires org.xerial.sqlitejdbc;

    opens com.learneco.app to javafx.fxml;
    opens com.example.learnecofx to javafx.fxml;

    exports com.learneco.app;
    exports com.learneco.app.config;
    exports com.learneco.app.dao;
    exports com.learneco.app.dao.impl;
    exports com.learneco.app.dao.impl.mapper;
    exports com.learneco.app.db;
    exports com.learneco.app.model;
    exports com.learneco.app.model.enums;
    exports com.learneco.app.service;
    exports com.learneco.app.session;
    exports com.learneco.app.util;
    exports com.example.learnecofx;
}
