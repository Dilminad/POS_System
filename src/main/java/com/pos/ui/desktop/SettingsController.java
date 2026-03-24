package com.pos.ui.desktop;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.util.Properties;

public class SettingsController {

    @FXML
    private TextField storeNameField;
    @FXML
    private TextField taxRateField;
    @FXML
    private TextField receiptFooterField;
    @FXML
    private Label statusLabel;

    private final String CONFIG_FILE = "store_config.properties";

    @FXML
    public void initialize() {
        loadSettings();
    }

    private void loadSettings() {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            Properties props = new Properties();
            props.load(in);
            storeNameField.setText(props.getProperty("store.name", "Enterprise POS"));
            taxRateField.setText(props.getProperty("store.taxrate", "0.0"));
            receiptFooterField.setText(props.getProperty("store.footer", "Thank you for shopping!"));
        } catch (Exception e) {
            System.out.println("Config file not found, using defaults.");
            storeNameField.setText("Enterprise POS");
            taxRateField.setText("0.0");
            receiptFooterField.setText("Thank you for shopping!");
        }
    }

    @FXML
    private void handleSaveSettings() {
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            Properties props = new Properties();
            props.setProperty("store.name", storeNameField.getText());

            // Validate Tax Rate
            Double.parseDouble(taxRateField.getText());
            props.setProperty("store.taxrate", taxRateField.getText());

            props.setProperty("store.footer", receiptFooterField.getText());

            props.store(out, "POS System Settings");
            setStatus("Settings saved successfully!", true);
        } catch (NumberFormatException e) {
            setStatus("Invalid Tax Rate. Must be a number.", false);
        } catch (Exception e) {
            setStatus("Failed to save settings: " + e.getMessage(), false);
        }
    }

    private void setStatus(String text, boolean success) {
        statusLabel.setText(text);
        statusLabel.setStyle(success ? "-fx-text-fill: #2ecc71;" : "-fx-text-fill: #e74c3c;");
    }
}
