package com.controllers;

import java.io.IOException;

import javafx.scene.Node;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;
import java.util.UUID;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;


public class ProfileController {

    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox, FriendList, contactList;

    @FXML private Button navRRButton;

    @FXML private Label idLabel, typeLabel;

    @FXML
    public void initialize() {
        
        BooleanBinding loggedOut = Session.loggedIn().not();
        BooleanBinding victim = Session.isRole(AccountType.VICTIM);
        BooleanBinding volunteer = Session.isRole(AccountType.VOLUNTEER);
        BooleanBinding admin = Session.isRole(AccountType.ADMIN);

        bindVisible(navLoginBox, loggedOut);
        bindVisible(navSignUpBox, loggedOut);
        bindVisible(navRRBox, victim.or(volunteer).or(loggedOut));
        bindVisible(navViewRequestsBox, Session.loggedIn());
        bindVisible(navFindShelterBox, Session.loggedIn());
        bindVisible(navMySheltersBox, admin);
        bindVisible(navLogOutBox, Session.loggedIn());
        bindVisible(navProfileBox, Session.loggedIn());

        navRRButton.textProperty().bind(Bindings.createStringBinding(() -> {
        AccountType role = Session.getRole();
        if (role == AccountType.VICTIM || role == null)    return "Create RR";
        if (role == AccountType.VOLUNTEER) return "Find RR";
        return "";
        }, Session.roleProperty()));

        setEmergencyContactBox();
        setIDandType();
        setFriendsBox();
    }

    private void setIDandType() {
        ReliefApplication app = ReliefApplication.getInstance();
        Account account = app.viewAccount();
        idLabel.setText("Account ID: " + account.getID().toString());
        typeLabel.setText("Account Type: " + account.getAccountType().toString());
    }

    private void setFriendsBox() {
        try {
            ReliefApplication app = ReliefApplication.getInstance();

            for (UUID id : app.viewAccount().getSavedAccounts()) {
                
                Account account = app.viewAccount(id);
                Label nameLabel = new Label(account.getFirstName() + " " + account.getLastName());
                nameLabel.setFont(Font.font("Bold", 18));
                Region space2 = new Region();
                HBox.setHgrow(space2, Priority.ALWAYS);
                Label emailLabel = new Label(account.getEmail());
                emailLabel.setFont(Font.font("Bold", 18));
                Region space4 = new Region();
                space4.setPrefWidth(10);
                Label phoneLabel = new Label(account.getPhoneNumber());
                phoneLabel.setFont(Font.font("Bold", 18));
                Region space3 = new Region();
                space3.setPrefWidth(20);

                HBox row = new HBox(nameLabel, space2, emailLabel, space4, phoneLabel, space3);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(0, 25, 0, 25));
                FriendList.getChildren().add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setEmergencyContactBox() {
        try {
            ReliefApplication app = ReliefApplication.getInstance();

            for (String contact : app.viewAccount().getEmergencyContact()) {
               
                
                Label nameLabel = new Label();
                nameLabel.setText(contact);
                nameLabel.setFont(Font.font("Bold", 18));
                nameLabel.setAlignment(Pos.CENTER);

                HBox row = new HBox(nameLabel);
                row.setAlignment(Pos.CENTER);
                row.setPadding(new Insets(0, 25, 0, 25));
                contactList.getChildren().add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bindVisible(Node node, BooleanBinding condition) {
        node.visibleProperty().bind(condition);
        node.managedProperty().bind(condition);
    }

    @FXML 
    private void addFriend() throws IOException {
        
    }

    @FXML
    private void removeFriend() throws IOException {
        
    }

    @FXML
    private void goToHome() throws IOException {
        App.setRoot("home");
    }

    @FXML
    private void goToMap() throws IOException {
        App.setRoot("map");
    }

    @FXML
    private void goToReliefRequest() throws IOException {
        if (Session.getRole() == AccountType.VICTIM || Session.getRole() == null) {
            App.setRoot("createreliefrequest");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            App.setRoot("findrequest");
        }
    }

    @FXML
    private void goToLogin() throws IOException {
        App.setRoot("login");
    }

    @FXML
    private void goToSignUp() throws IOException {
        App.setRoot("signupselection");
    }

    @FXML
    private void goToViewRequest() throws IOException {
        if (Session.getRole() == AccountType.VICTIM) {
            App.setRoot("viewrequestvictim");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            App.setRoot("viewrequestvolunteer");
        }
    }

    @FXML
    private void goToFindShelter() throws IOException {
        App.setRoot("findshelters");
    }

    @FXML
    private void goToMyShelters() throws IOException {
        App.setRoot("my_shelters");
    }

    @FXML
    private void logOut() throws IOException {
        ReliefApplication app = ReliefApplication.getInstance();
        app.logout();
        App.setRoot("home");
        Session.setRole(null);
    }

    @FXML 
    private void goToProfile() throws IOException {
        // Button that does nothing
    }

}
