
package com.laundrylink.ui.common;

import com.laundrylink.bl.model.User;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** Shared JavaFX layout for all role dashboards. */
public abstract class AbstractDashboardProvider
        implements DashboardProvider {

    protected abstract List<UseCaseScreen> screens();

    protected abstract String dashboardTitle();

    @Override
    public Parent build(User user, Runnable onLogout) {

        // MAIN DASHBOARD ROOT

        BorderPane root = new BorderPane();
        root.getStyleClass().add("dashboard-root");

        // SIDEBAR

        VBox navigation = new VBox(10);
        navigation.getStyleClass().add("sidebar");

        Label brand = new Label("Laundry Link");
        brand.getStyleClass().add("sidebar-title");

        navigation.getChildren().add(brand);

        Label roleLabel = new Label(dashboardTitle());
        roleLabel.getStyleClass().add("sidebar-role");

        navigation.getChildren().add(roleLabel);

        Region menuSpacer = new Region();
        menuSpacer.setMinHeight(10);

        navigation.getChildren().add(menuSpacer);

        // MAIN WORKSPACE

        BorderPane workspace = new BorderPane();
        workspace.getStyleClass().add("dashboard-workspace");

        UseCaseScreen[] activeScreen = {null};

        // TOP HEADER

        Label pageTitle = new Label(dashboardTitle());
        pageTitle.getStyleClass().add("page-title");

        Label identity = new Label(user.getName() + "  ·  " + user.getRole().name());
        identity.getStyleClass().add("header-identity");

        Button logout = new Button("Logout");
        logout.getStyleClass().add("button-secondary");

        logout.setOnAction(event -> {

            if (activeScreen[0] != null) {
                activeScreen[0].onLeaving();
            }

            onLogout.run();
        });

        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);

        HBox titleBar = new HBox(
                16,
                pageTitle,
                titleSpacer,
                identity,
                logout
        );

        titleBar.getStyleClass().add("title-bar");

        workspace.setTop(titleBar);

        // WELCOME CONTENT

        Label welcome = new Label(
                "Welcome back, " + user.getName()
        );

        welcome.getStyleClass().add(
                "dashboard-welcome-title"
        );

        Label welcomeSubtitle = new Label(
                "Choose an option from the menu to manage your laundry workflow."
        );

        welcomeSubtitle.getStyleClass().add(
                "dashboard-welcome-subtitle"
        );

        VBox welcomeCard = new VBox(
                10,
                welcome,
                welcomeSubtitle
        );
        welcomeCard.getStyleClass().add("welcome-card");

        VBox firstPage = new VBox(welcomeCard);
        firstPage.setPadding(new Insets(30));
        firstPage.getStyleClass().add("content-area");

        workspace.setCenter(firstPage);

        // NAVIGATION BUTTONS

        List<Button> navigationButtons = new ArrayList<>();

        for (UseCaseScreen screen : screens()) {

            Button menuButton = new Button(screen.title());

            menuButton.setMaxWidth(Double.MAX_VALUE);

            menuButton.getStyleClass().add("nav-button");

            navigationButtons.add(menuButton);

            menuButton.setOnAction(event -> {

                // Leave previously opened screen.

                if (activeScreen[0] != null) {
                    activeScreen[0].onLeaving();
                }

                activeScreen[0] = screen;

                pageTitle.setText(screen.title());

                // Update active navigation style.

                for (Button button : navigationButtons) {
                    button.getStyleClass().remove(
                            "nav-button-active"
                    );
                }

                if (!menuButton.getStyleClass().contains(
                        "nav-button-active"
                )) {
                    menuButton.getStyleClass().add(
                            "nav-button-active"
                    );
                }

                // Build selected use-case screen.

                VBox content = new VBox(screen.build());

                content.setPadding(new Insets(24));

                content.getStyleClass().add("content-area");

                // Add scrolling for longer screens.

                ScrollPane scrollPane = new ScrollPane(content);

                scrollPane.setFitToWidth(true);
                scrollPane.setPannable(true);

                scrollPane.getStyleClass().add(
                        "workspace-scroll"
                );

                workspace.setCenter(scrollPane);
            });

            navigation.getChildren().add(menuButton);
        }

        // PUSH LOGOUT TO BOTTOM

        Region bottomSpacer = new Region();

        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        navigation.getChildren().add(bottomSpacer);

        // FINAL LAYOUT

        root.setLeft(navigation);
        root.setCenter(workspace);

        return root;
    }
}
