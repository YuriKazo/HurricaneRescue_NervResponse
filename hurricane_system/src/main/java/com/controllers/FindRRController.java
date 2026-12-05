package com.controllers;

import java.io.IOException;
import java.util.ArrayList;

import javafx.scene.Node;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;

public class FindRRController {
    @FXML private VBox requestContainer;
    @FXML private Label lbl_request_message;
    private boolean showAll;


    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;

    @FXML private Button navRRButton;

    @FXML
    public void initialize() {
        initializeNavBar();
        showRequests();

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
    private void goToHome() throws IOException {
        App.setRoot("home");
    }

    @FXML
    private void goToMap() throws IOException {
        App.setRoot("map");
    }

    @FXML
    private void goToReliefRequest() {
        showRequests();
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
        Session.setRole(null);
        App.setRoot("home");
    }

    @FXML 
    private void goToProfile() throws IOException {
        App.setRoot("profile");
    }

    
    @FXML
    private void viewAllRequests() {
        showAll = true;
        showRequests();
    }

    @FXML
    private void viewAvailableRequests() {
        showAll = false;
        showRequests();
    }

    @FXML
    private void showRequests() {
        ReliefApplication app = ReliefApplication.getInstance();
        requestContainer.getChildren().clear();
        lbl_request_message.setText("");
        if (!(app.viewAccount() instanceof Volunteer)) {
            lbl_request_message.setText("Please log in as a volunteer to find and accept requests.");
            return;
        }
        ArrayList<ReliefRequest> requests;
        if (showAll) requests = app.getAllRequests();
        else requests = app.getAvailableRequests();

        for (ReliefRequest request : requests) {
            Runnable accept = null;
            if (request.getStatus() == Status.NOT_ACCEPTED) {
                accept = () -> acceptRequest(request);
            }
            try {
                requestContainer.getChildren().add(RequestCardController.create(request, accept, null));
            } catch (IOException e) {
                lbl_request_message.setText("Unable to open requestcard.fxml. Copy the matching FXML files and rebuild.");
                return;
            }
        }
        if (requests.isEmpty()) lbl_request_message.setText("No requests to display.");
        else lbl_request_message.setText(requests.size() + (showAll ? " requests (all statuses)." : " available requests."));
    }

    private void acceptRequest(ReliefRequest request) {
        if (!ReliefApplication.getInstance().acceptRequest(request.getID())) {
            lbl_request_message.setText("Unable to accept. The request may already be assigned, or you have an active request.");
            return;
        }
        try {
            App.setRoot("viewrequestvolunteer");
        } catch (IOException e) {
            showRequests();
            lbl_request_message.setText("Request accepted. Open View Req to see your assignment.");
        }
    }
}
