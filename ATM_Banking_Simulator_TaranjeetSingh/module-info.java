module ATMBankingSimulator {
    requires javafx.controls;
    requires java.sql;

    opens application to javafx.graphics;
    opens ca.campusbank.atm.ui to javafx.graphics;
    opens ca.campusbank.atm.model to javafx.base;

    exports application;
    exports ca.campusbank.atm.model;
    exports ca.campusbank.atm.service;
    exports ca.campusbank.atm.dao;
    exports ca.campusbank.atm.ui;
}