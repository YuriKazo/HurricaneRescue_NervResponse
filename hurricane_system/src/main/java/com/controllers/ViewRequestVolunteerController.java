package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;

import javafx.scene.Node;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;

public class ViewRequestVolunteerController {
    @FXML private VBox requestContainer;
    @FXML private CheckBox showAllRequests;
    @FXML private Label lbl_request_message;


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
        /*if (Session.getRole() == AccountType.VICTIM) {
            App.setRoot("viewrequestvictim");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            App.setRoot("viewrequestvolunteer");
        } */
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
    private void showRequests() {
        ReliefApplication app = ReliefApplication.getInstance();
        ArrayList<ReliefRequest> requests;
        if (showAllRequests.isSelected()) requests = app.getAllRequests();
        else requests = app.getMyRequests();
        requestContainer.getChildren().clear();
        lbl_request_message.setText("");
        if (requests.isEmpty()) {
            lbl_request_message.setText("No requests to display. Use Show all requests to see the full list.");
            return;
        }
        for (ReliefRequest request : requests) {
            Runnable complete = null;
            Account account = app.viewAccount();
            if (account instanceof Victim && account.getID().equals(request.getRequestorID())
                    && request.getStatus() != Status.COMPLETED) {
                complete = () -> completeRequest(request);
            }
            try {
                requestContainer.getChildren().add(RequestCardController.create(request, null, complete));
            } catch (IOException e) {
                lbl_request_message.setText("Unable to open requestcard.fxml. Rebuild the project.");
            }
        }
    }

    private void completeRequest(ReliefRequest request) {
        if (!ReliefApplication.getInstance().completeOwnRequest(request.getID())) {
            lbl_request_message.setText("Unable to complete this request.");
            return;
        }
        showRequests();
    }

    @FXML
    private void addRemoveCapabilities() {
        Account account = ReliefApplication.getInstance().viewAccount();
        if (!(account instanceof Volunteer)) return;
        Volunteer volunteer = (Volunteer) account;
        ArrayList<CheckBox> boxes = new ArrayList<>();
        VBox choices = new VBox(10);
        for (Abilities ability : Abilities.values()) {
            CheckBox box = new CheckBox(ability.name().replace('_', ' '));
            box.setSelected(volunteer.getAbilities().contains(ability));
            choices.getChildren().add(box);
            boxes.add(box);
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Your abilities");
        dialog.getDialogPane().setContent(choices);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        ArrayList<Abilities> selected = new ArrayList<>();
        for (int i = 0; i < boxes.size(); i++) if (boxes.get(i).isSelected()) selected.add(Abilities.values()[i]);
        volunteer.setAbilities(selected);
        ReliefApplication.getInstance().saveAccount(volunteer.getID());
    }
}
