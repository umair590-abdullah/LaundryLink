package com.laundrylink.ui.customer;

import com.laundrylink.bl.controller.RegistrationController;
import com.laundrylink.bl.controller.RegistrationController.RegistrationResult;
import com.laundrylink.ui.common.LoginScreen;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** UC1 form. It collects input; RegistrationController checks it and DAO saves it. */
public class RegisterCustomerScreen extends UseCaseScreen {
    private final RegistrationController controller = new RegistrationController();
    public RegisterCustomerScreen() { }

    @Override public String title() { return "Register customer"; }
    @Override public Node build() {
        controller.clickRegister();
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        TextField name = field("Full name");
        TextField phone = field("Pakistani mobile (03XXXXXXXXX)");
        TextField email = field("Email address");
        TextField cnic = field("CNIC (13 digits)");
        PasswordField password = new PasswordField(); password.setPromptText("Password (8+ chars, letter and digit)"); password.getStyleClass().add("form-field");
        PasswordField confirm = new PasswordField(); confirm.setPromptText("Confirm password"); confirm.getStyleClass().add("form-field");
        Label message = new Label(controller.showRegistrationForm());
        TextField link = field("Verification link appears after registration"); link.setEditable(false); link.setVisible(false); link.setManaged(false);
        Button register = new Button("Create account"); register.getStyleClass().add("button-primary");
        Button verify = new Button("Open verification link"); verify.setVisible(false); verify.setManaged(false);
        verify.getStyleClass().add("button-secondary");
        Button signIn = new Button("Go to sign in");
        register.setOnAction(event -> {
            RegistrationResult result = controller.submitRegistration(name.getText(), phone.getText(), email.getText(),
                    cnic.getText(), password.getText(), confirm.getText());
            showMessage(message, result.message(), result.success());
            if (result.success()) {
                link.setText(result.verificationLink()); link.setVisible(true); link.setManaged(true);
                verify.setVisible(true); verify.setManaged(true); register.setDisable(true);
            } else if (result.duplicate()) {
                signIn.setText("Go to sign in (email already registered)");
            }
        });
        verify.setOnAction(event -> {
            RegistrationResult result = controller.openVerificationLink(email.getText(), controllerTokenFromLink(link.getText()));
            showMessage(message, result.message(), result.success());
            if (result.success()) { verify.setDisable(true); signIn.setText("Sign in with your new account"); }
        });
        signIn.setOnAction(event -> {
            if (signIn.getScene() != null) new LoginScreen((Stage) signIn.getScene().getWindow()).show();
        });
        GridPane form = new GridPane(); form.setHgap(12); form.setVgap(10);
        form.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints labelColumn = new ColumnConstraints(120);
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        fieldColumn.setFillWidth(true);
        form.getColumnConstraints().addAll(labelColumn, fieldColumn);
        String[] labels = {"Name", "Phone", "Email", "CNIC", "Password", "Confirm"};
        TextField[] fields = {name, phone, email, cnic, password, confirm};
        for (int i=0; i<labels.length; i++) {
            fields[i].setMaxWidth(Double.MAX_VALUE);
            form.add(new Label(labels[i]), 0, i);
            form.add(fields[i], 1, i);
        }
        VBox root = new VBox(14, heading, form, new HBox(10, register, signIn), message, link, verify);
        root.getStyleClass().add("customer-form");
        root.setPadding(new Insets(8));
        root.setMaxWidth(Double.MAX_VALUE);
        return root;
    }

    private static TextField field(String prompt) { TextField field = new TextField(); field.setPromptText(prompt); field.getStyleClass().add("form-field"); return field; }
    private static String controllerTokenFromLink(String value) {
        int index = value == null ? -1 : value.lastIndexOf("token=");
        return index < 0 ? "" : value.substring(index + "token=".length());
    }
    private static void showMessage(Label label, String text, boolean success) {
        label.setText(text == null ? "Please try again." : text);
        label.getStyleClass().removeAll("message-error", "message-success");
        label.getStyleClass().add(success ? "message-success" : "message-error");
        label.setWrapText(true);
    }
}
