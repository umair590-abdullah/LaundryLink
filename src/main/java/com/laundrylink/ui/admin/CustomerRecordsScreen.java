package com.laundrylink.ui.admin;

import com.laundrylink.bl.controller.CustomerRecordsController;
import com.laundrylink.ui.common.UseCaseScreen;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.*;

/** UC12 customer search, history, edit lock and deactivate. */
public class CustomerRecordsScreen extends UseCaseScreen {
    private final CustomerRecordsController controller = new CustomerRecordsController();
    private List<Map<String,Object>> customers = List.of();
    @Override public String title() { return "Maintain customer records"; }

    @Override public Node build() {
        Label heading = new Label(title()); heading.getStyleClass().add("page-title");
        TextField query = new TextField(); query.setPromptText("Search name, email or phone"); query.setMaxWidth(Double.MAX_VALUE);
        TableView<Map<String,Object>> list = new TableView<>(); list.setPrefHeight(210);
        for (String key : List.of("name", "email", "phone", "account_status")) list.getColumns().add(column(titleCase(key), key));
        TextField name = new TextField(), email = new TextField(), phone = new TextField();
        name.setPromptText("Name"); email.setPromptText("Email"); phone.setPromptText("Phone");
        Label profileTitle = new Label("Customer profile"); profileTitle.getStyleClass().add("section-title");
        VBox profile = new VBox(10, profileTitle, new HBox(8,name,email,phone)); profile.getStyleClass().add("profile-card");
        TableView<Map<String,Object>> history = new TableView<>(); history.setPrefHeight(190);
        Label historyTitle = new Label("Order history"); historyTitle.getStyleClass().add("section-title");
        Label msg = new Label(); int[] selected = {-1};
        Button search = new Button("Search"); search.getStyleClass().add("button-primary");
        search.setOnAction(e -> { try { customers = controller.search(query.getText()); list.getItems().setAll(customers); history.getItems().clear(); selected[0] = -1; if(customers.isEmpty()) msg.setText("Account not found. Hint: register through UC1."); else msg.setText("Found " + customers.size() + " customer(s)."); } catch(Exception ex) { msg.setText(ex.getMessage()); } });
        list.getSelectionModel().selectedIndexProperty().addListener((o,a,b) -> {
            if(b.intValue()<0 || b.intValue()>=customers.size()) return;
            var x=customers.get(b.intValue()); selected[0]=((Number)x.get("id")).intValue();
            name.setText(String.valueOf(x.get("name"))); email.setText(String.valueOf(x.get("email"))); phone.setText(String.valueOf(x.get("phone")));
            List<Map<String,Object>> rows = controller.history(selected[0]);
            history.getItems().setAll(rows); history.getColumns().clear();
            if(!rows.isEmpty()) for(String key:rows.get(0).keySet()) history.getColumns().add(column(titleCase(key),key));
        });
        Button lock = new Button("Edit / acquire record lock"); lock.setOnAction(e->{try{if(selected[0]<0)throw new IllegalArgumentException("Select a customer first.");msg.setText(controller.lock(selected[0]));}catch(Exception ex){msg.setText(ex.getMessage());}});
        Button save = new Button("Save profile"); save.getStyleClass().add("button-primary"); save.setOnAction(e->{try{if(selected[0]<0)throw new IllegalArgumentException("Select a customer first.");controller.save(selected[0],name.getText(),email.getText(),phone.getText());msg.setText("Customer profile saved and audited.");search.fire();}catch(Exception ex){msg.setText(ex.getMessage());}});
        Button deactivate = new Button("Deactivate customer"); deactivate.getStyleClass().add("button-danger"); deactivate.setOnAction(e->{if(selected[0]<0)return;if(new Alert(Alert.AlertType.CONFIRMATION,"Deactivate account? Order history will remain.",ButtonType.YES,ButtonType.NO).showAndWait().orElse(ButtonType.NO)==ButtonType.YES)try{controller.deactivate(selected[0]);msg.setText("Customer is inactive and can no longer log in.");search.fire();}catch(Exception ex){msg.setText(ex.getMessage());}});
        return new VBox(12, heading, new HBox(8,query,search), list, profile, historyTitle, history, new HBox(8,lock,save,deactivate), msg);
    }
    private static TableColumn<Map<String,Object>,String> column(String title,String key){TableColumn<Map<String,Object>,String> c=new TableColumn<>(title);c.setCellValueFactory(v->new javafx.beans.property.ReadOnlyStringWrapper(String.valueOf(v.getValue().get(key))));return c;}
    private static String titleCase(String value){String s=value.replace('_',' ');return s.isEmpty()?s:Character.toUpperCase(s.charAt(0))+s.substring(1);}
}
