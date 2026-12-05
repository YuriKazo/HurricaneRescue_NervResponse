package com.controllers;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.beans.binding.Bindings;
import javafx.scene.control.Label;

import java.io.IOException;
//import java.lang.classfile.Label;

import com.model.*;

import com.relief.App;

public class SignUpController {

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
        bindVisible(navViewRequestsBox, victim.or(volunteer));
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
    private void selectVictim () throws IOException {
        ReliefApplication app = ReliefApplication.getInstance();
        app.accountTypeSelect(AccountType.VICTIM);
        App.setRoot("signup");
    }

    @FXML 
    private void selectVolunteer () throws IOException {
        ReliefApplication app = ReliefApplication.getInstance();
        app.accountTypeSelect(AccountType.VOLUNTEER);
        App.setRoot("signup");
    }

    @FXML 
    private void selectAdmin () throws IOException {
        ReliefApplication app = ReliefApplication.getInstance();
        app.accountTypeSelect(AccountType.ADMIN);
        App.setRoot("signup");
    }

    @FXML
    private Button signUpButton;

    @FXML
    private TextField txt_first_name;

    @FXML
    private TextField txt_last_name;

    @FXML
    private TextField txt_email;

    @FXML
    private TextField txt_phone_number;

    @FXML
    private PasswordField txt_password, txt_confirm_password;

    @FXML 
    private Label errorLabel;

    @FXML
    private void signUp() {
        String fN = txt_first_name.getText();
        String lN = txt_last_name.getText();
        String eM = txt_email.getText();
        String pW = txt_password.getText();
        String pN = txt_phone_number.getText();
        String cPW = txt_confirm_password.getText();

        if (!pW.equals(cPW)) {
            errorLabel.setText("Error: Passwords do not match");
            return;
        }

        if (fN.isEmpty() || lN.isEmpty() || eM.isEmpty() || pW.isEmpty() || pN.isEmpty()) {
            errorLabel.setText("Error: Empty Field");
            return;
        }

        if (pW.length() < 8) {
            errorLabel.setText("Error: Password must be at least 8 characters");
            return;
        }

        ReliefApplication app = ReliefApplication.getInstance();

        if (app.createAccount(fN, lN, eM, pW, pN, app.getTypeSelection()) == null) {
            errorLabel.setText("Error: Empty Field or Taken Email");
            return;
        }

        if (!app.login(eM, pW)) {
            errorLabel.setText("Invalid email or password");
            return;
        }

        try {
            if (app.viewAccount().getAccountType() == AccountType.ADMIN)
                Session.setRole(AccountType.ADMIN);
            else if (app.viewAccount().getAccountType() == AccountType.VOLUNTEER)
                Session.setRole(AccountType.VOLUNTEER);
            else if (app.viewAccount().getAccountType() == AccountType.VICTIM)
                Session.setRole(AccountType.VICTIM);
            App.setRoot("home");
        } catch (java.io.IOException e) {
            errorLabel.setText("Unable to login");
        }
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
        // Button that does nothing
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
        Session.setRole(null);
    }

    @FXML 
    private void goToProfile() throws IOException {
        App.setRoot("profile");
    }

}
