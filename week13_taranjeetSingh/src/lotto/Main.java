package lotto;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private static final int MAX_RUNS = 5;
    private static final int MIN_ALLOWED = 0;
    private static final int MAX_ALLOWED = 100;

    private final Hashtable<Integer, String> runHistory = new Hashtable<>();
    private int runCount = 0;

    @Override
    public void start(Stage stage) {
        TextField minInput = new TextField("0");
        TextField maxInput = new TextField("100");
        TextField qtyInput = new TextField("6");

        Button generateBtn = new Button("Generate Lotto Numbers");
        Label latestLabel = new Label("Latest Result: -");
        Label statusLabel = new Label("Status Message: Ready (0 of " + MAX_RUNS + " runs used)");
        ListView<String> historyView = new ListView<>();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Minimum Number:"), 0, 0);
        form.add(minInput, 1, 0);
        form.add(new Label("Maximum Number:"), 0, 1);
        form.add(maxInput, 1, 1);
        form.add(new Label("Quantity of Balls:"), 0, 2);
        form.add(qtyInput, 1, 2);

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(
                form,
                generateBtn,
                latestLabel,
                new Label("Run History:"),
                historyView,
                statusLabel
        );

        generateBtn.setOnAction(event -> {
            if (runCount >= MAX_RUNS) {
                statusLabel.setText("Status Message: Maximum of " + MAX_RUNS + " runs reached.");
                return;
            }

            String minText = minInput.getText().trim();
            String maxText = maxInput.getText().trim();
            String qtyText = qtyInput.getText().trim();

            if (minText.isEmpty() || maxText.isEmpty() || qtyText.isEmpty()) {
                statusLabel.setText("Status Message: All fields are required.");
                return;
            }

            int min;
            int max;
            int qty;

            try {
                min = Integer.parseInt(minText);
                max = Integer.parseInt(maxText);
                qty = Integer.parseInt(qtyText);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Status Message: Enter whole numbers only.");
                return;
            }

            if (min < MIN_ALLOWED || min > MAX_ALLOWED || max < MIN_ALLOWED || max > MAX_ALLOWED) {
                statusLabel.setText("Status Message: Min and Max must be between 0 and 100.");
                return;
            }

            if (min > max) {
                statusLabel.setText("Status Message: Minimum cannot be greater than Maximum.");
                return;
            }

            int totalAvailable = max - min + 1;
            if (qty <= 0 || qty > totalAvailable) {
                statusLabel.setText("Status Message: Quantity must be between 1 and " + totalAvailable + ".");
                return;
            }

            generateBtn.setDisable(true);
            statusLabel.setText("Status Message: Generating and saving...");

            Thread worker = new Thread(() -> {
                SecureRandom random = new SecureRandom();
                List<Integer> picked = new ArrayList<>();

                while (picked.size() < qty) {
                    int num = random.nextInt(totalAvailable) + min;
                    if (!picked.contains(num)) {
                        picked.add(num);
                    }
                }

                Collections.sort(picked);

                String resultText = "";
                for (int i = 0; i < picked.size(); i++) {
                    if (i > 0) {
                        resultText += ", ";
                    }
                    resultText += picked.get(i);
                }

                final String finalResult = resultText;
                LottoDao dao = new LottoDao();

                try {
                    dao.save(min, max, qty, finalResult);

                    Platform.runLater(() -> {
                        runCount++;
                        runHistory.put(runCount, finalResult);
                        latestLabel.setText("Latest Result: " + runHistory.get(runCount));

                        historyView.getItems().clear();
                        for (int i = runCount; i >= 1; i--) {
                            historyView.getItems().add("Run " + i + ": " + runHistory.get(i));
                        }

                        statusLabel.setText("Status Message: Saved Run " + runCount + " of " + MAX_RUNS + ".");
                        if (runCount < MAX_RUNS) {
                            generateBtn.setDisable(false);
                        }
                    });
                } catch (SQLException ex) {
                    Platform.runLater(() -> {
                        generateBtn.setDisable(false);
                        statusLabel.setText("Status Message: DB Error - " + ex.getMessage());
                    });
                }
            });

            worker.setDaemon(true);
            worker.start();
        });

        Scene scene = new Scene(root, 420, 420);
        stage.setTitle("Lab6_TaranjeetSingh");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}