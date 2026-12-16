package ca.campusbank.atm.ui;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.AtmService;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView {
    private final VBox root = new VBox(10);

    public LoginView(AtmService atmService, Consumer<Account> onLoginSuccess) {
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Campus Bank ATM Login");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField accountField = new TextField();
        accountField.setPromptText("Account Number");
        accountField.setMaxWidth(250);

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");
        pinField.setMaxWidth(250);

        Button loginButton = new Button("Login");
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(24, 24);
        progressIndicator.setVisible(false);

        Label statusLabel = new Label();

        loginButton.setOnAction(e -> {
            String accNum = accountField.getText();
            String pin = pinField.getText();

            if (accNum == null || accNum.isBlank() || pin == null || pin.isBlank()) {
                statusLabel.setText("Please enter both account number and PIN.");
                return;
            }

            Task<Account> loginTask = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return atmService.login(accNum, pin);
                }
            };

            loginButton.disableProperty().bind(loginTask.runningProperty());
            progressIndicator.visibleProperty().bind(loginTask.runningProperty());
            statusLabel.setText("Processing...");

            loginTask.setOnSucceeded(ev -> {
                statusLabel.setText("Successful");
                onLoginSuccess.accept(loginTask.getValue());
            });

            loginTask.setOnFailed(ev -> {
                Throwable ex = loginTask.getException();
                statusLabel.setText(ex != null && ex.getMessage() != null
                        ? ex.getMessage()
                        : "Failed: Unable to log in.");
            });

            Thread thread = new Thread(loginTask);
            thread.setDaemon(true);
            thread.start();
        });

        root.getChildren().addAll(
            titleLabel, accountField, pinField, loginButton, progressIndicator, statusLabel
        );
    }

    public Parent getRoot() {
        return root;
    }
}