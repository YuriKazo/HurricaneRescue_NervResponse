package com.controllers;

import java.io.IOException;

import javafx.scene.Node;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;


public class MySheltersController {

    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;

    @FXML private Button navRRButton;

    @FXML
    public void initialize() { 
        initializeNavBar();
    }

    private void initializeNavBar() {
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
    }

    private void bindVisible(Node node, BooleanBinding condition) {
        node.visibleProperty().bind(condition);
        node.managedProperty().bind(condition);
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
        // Button that does nothing
    }

    @FXML
    private void logOut() throws IOException {
        ReliefApplication app = ReliefApplication.getInstance();
        app.logout();
        Session.setRole(null);
    }

    @FXML 
    private void goToProfile() throws IOException {
        App.setRoot("profile");
    }

    @FXML 
    private void showQueue() throws IOException {

    }

    @FXML 
    private void showVictims() throws IOException {
        
    }
    
    @FXML 
    private void showResources() throws IOException {
        
    }

    @FXML 
    private void viewAnotherShelter() throws IOException {
        
    }
}
