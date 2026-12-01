
package com.laundrylink.ui.common;

import com.laundrylink.bl.controller.AuthController;
import com.laundrylink.bl.controller.AuthResult;
import com.laundrylink.bl.model.Role;
import com.laundrylink.bl.model.User;
import com.laundrylink.ui.admin.AdminDashboardProvider;
import com.laundrylink.ui.customer.CustomerDashboardProvider;
import com.laundrylink.ui.customer.RegisterCustomerScreen;
import com.laundrylink.ui.staff.StaffDashboardProvider;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;

/** Shared email/password login for customers, staff and administrators. */
public class LoginScreen {

    private static final int AUTH_SCENE_WIDTH = 980;
    private static final int AUTH_SCENE_HEIGHT = 680;

    private final Stage stage;
    private final AuthController authController = new AuthController();

    private final Map<Role, DashboardProvider> dashboards =
            new EnumMap<>(Role.class);

    private Label message;

    public LoginScreen(Stage stage) {
        this.stage = stage;

        dashboards.put(Role.CUSTOMER, new CustomerDashboardProvider());
        dashboards.put(Role.STAFF, new StaffDashboardProvider());
        dashboards.put(Role.ADMIN, new AdminDashboardProvider());
    }

    public void show() {

        // LEFT BRANDING PANEL

        Label brand = new Label("Laundry Link");
        brand.getStyleClass().add("login-brand");

        Label tagline = new Label(
                "Laundry care,\nbeautifully organized."
        );

        tagline.getStyleClass().add("login-tagline");
        tagline.setWrapText(true);

        Label description = new Label(
                "A single workspace for customers, staff and administrators.\n\n" +
                "Place and track orders, manage laundry operations,\n" +
                "and keep every service moving smoothly."
        );

        description.getStyleClass().add("login-description");
        description.setWrapText(true);

        VBox hero = new VBox(20, brand, tagline, description);

        hero.getStyleClass().add("login-hero");
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(48));

        // RIGHT LOGIN PANEL

        Label title = new Label("Welcome back");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label(
                "Sign in with your Laundry Link account to continue."
        );

        subtitle.getStyleClass().add("login-subtitle");
        subtitle.setWrapText(true);

        TextField email = new TextField();
        email.setPromptText("Email address");
        email.getStyleClass().add("form-field");
        email.setMaxWidth(Double.MAX_VALUE);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.getStyleClass().add("form-field");
        password.setMaxWidth(Double.MAX_VALUE);

        Label emailLabel = new Label("Email address");
        emailLabel.getStyleClass().add("field-label");
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");

        // SIGN IN BUTTON

        Button login = new Button("Sign in");
        login.getStyleClass().add("button-primary");
        login.setMaxWidth(Double.MAX_VALUE);

        // CUSTOMER REGISTRATION BUTTON

        Button register = new Button("Create customer account");
        register.getStyleClass().add("button-secondary");
        register.setMaxWidth(Double.MAX_VALUE);

        // MESSAGE AREA

        message = new Label();
        message.getStyleClass().add("login-message");
        message.setWrapText(true);

        // EXISTING FUNCTIONALITY

        login.setDefaultButton(true);

        login.setOnAction(event ->
                signIn(email.getText(), password.getText())
        );

        register.setOnAction(event ->
                showRegistration()
        );

        VBox form = new VBox(
                15,
                title,
                subtitle,
                emailLabel,
                email,
                passwordLabel,
                password,
                login,
                register,
                message
        );

        form.getStyleClass().add("login-form");
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(48));
        form.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(form, Priority.ALWAYS);

        // MAIN LOGIN LAYOUT

        HBox root = new HBox(hero, form);

        root.getStyleClass().add("login-shell");
        root.setAlignment(Pos.CENTER);

        stage.setMinWidth(900);
        stage.setMinHeight(620);
        showAuthScene(root, "Laundry Link - Sign in");
    }

    private void signIn(String email, String password) {

        try {

            AuthResult result = authController.login(email, password);

            message.setText(result.message());

            message.getStyleClass().removeAll(
                    "message-success",
                    "message-error"
            );

            message.getStyleClass().add(
                    result.success()
                            ? "message-success"
                            : "message-error"
            );

            if (result.success()) {
                showDashboard(result.user());
            }

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
    }

    private void showDashboard(User user) {

        DashboardProvider provider = dashboards.get(user.getRole());

        stage.setTitle("Laundry Link - " + provider.role());
        stage.setMinWidth(1050);
        stage.setMinHeight(680);

        stage.setScene(
                scene(
                        provider.build(
                                user,
                                () -> {
                                    authController.logout();
                                    show();
                                }
                        ),
                        1180,
                        760
                )
        );
    }

    private void showRegistration() {

        RegisterCustomerScreen screen =
                new RegisterCustomerScreen();

        Button back = new Button("Back to sign in");
        back.getStyleClass().add("button-secondary");

        back.setOnAction(event -> show());

        VBox page = new VBox(
                18,
                back,
                screen.build()
        );

        page.getStyleClass().add("registration-page");

        showAuthScene(page, "Laundry Link - Create account");
    }

    /** Keep authentication views at one size and preserve the user's window state. */
    private void showAuthScene(Parent root, String title) {
        boolean wasShowing = stage.isShowing();
        boolean wasMaximized = wasShowing && stage.isMaximized();
        double previousWidth = stage.getWidth();
        double previousHeight = stage.getHeight();

        stage.setTitle(title);
        stage.setScene(scene(root, AUTH_SCENE_WIDTH, AUTH_SCENE_HEIGHT));

        if (!wasShowing) {
            stage.sizeToScene();
        } else if (wasMaximized) {
            stage.setMaximized(true);
        } else {
            stage.setWidth(Math.max(previousWidth, stage.getMinWidth()));
            stage.setHeight(Math.max(previousHeight, stage.getMinHeight()));
        }

        if (!wasShowing) {
            stage.show();
        }
    }

    private void showError(String text) {

        if (message == null) {
            return;
        }

        message.setText(
                "Error: " +
                (text == null ? "Please try again." : text)
        );

        message.getStyleClass().removeAll("message-success");

        if (!message.getStyleClass().contains("message-error")) {
            message.getStyleClass().add("message-error");
        }
    }

    private Scene scene(
            javafx.scene.Parent root,
            int width,
            int height
    ) {

        Scene scene = new Scene(root, width, height);

        var stylesheet =
                getClass().getResource("/styles/app.css");

        if (stylesheet != null) {
            scene.getStylesheets().add(
                    stylesheet.toExternalForm()
            );
        }

        return scene;
    }
}
