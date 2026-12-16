package application;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.AtmService;
import ca.campusbank.atm.ui.DashboardView;
import ca.campusbank.atm.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private Stage primaryStage;
    private final AtmService atmService = new AtmService();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("Campus Bank ATM Simulator");
        showLogin();
        primaryStage.show();
    }

    public void showLogin() {
        LoginView loginView = new LoginView(atmService, this::showDashboard);
        primaryStage.setScene(new Scene(loginView.getRoot(), 420, 280));
    }

    public void showDashboard(Account account) {
        DashboardView dashboardView = new DashboardView(account, atmService, this::showLogin);
        primaryStage.setScene(new Scene(dashboardView.getRoot(), 680, 460));
    }

    public static void main(String[] args) {
        launch(args);
    }
}