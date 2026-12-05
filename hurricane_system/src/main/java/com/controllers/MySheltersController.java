package com.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.model.*;
import com.relief.App;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MySheltersController {
    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox;
    @FXML private VBox navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;
    @FXML private Button navRRButton, editButton;
    @FXML private Label shelterName, shelterLocation, phoneNumber, availableSpaces, totalSpaces;
    @FXML private Label residentCount, waterRemaining, message, resourceWater, resourceCapacity;
    @FXML private Label residentMessage, signOutMessage, resourceMessage, detailsMessage, signOutTitle;
    @FXML private ComboBox<String> shelterPicker, disabilityChoice;
    @FXML private VBox victimsPanel, resourcesPanel, residentsList;
    @FXML private VBox residentForm, signOutForm, resourceForm, detailsForm;
    @FXML private HBox summaryCards, tabBar;
    @FXML private ToggleButton victimsToggle, resourcesToggle;
    @FXML private TextField residentName, residentAge, residentPeople, signOutPeople;
    @FXML private TextField waterField, capacityField, nameField, phoneField;

    private ReliefApplication app = ReliefApplication.getInstance();
    private ArrayList<Shelter> shelters;
    private Shelter shelter;
    private ShelterResident leavingResident;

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
<<<<<<< HEAD
=======

        disabilityChoice.getItems().add("None");
        for (Disabilities value : Disabilities.values()) {
            disabilityChoice.getItems().add(value.name());
        }
        loadShelters();

>>>>>>> main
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
        App.setRoot("home");
    }

    @FXML 
    private void goToProfile() throws IOException {
        App.setRoot("profile");
    }

    private void loadShelters() {
        shelters = app.getManagedShelters();
        for (Shelter item : shelters) {
            shelterPicker.getItems().add(item.getName());
        }
        setShown(shelterPicker, shelters.size() > 1);
        if (shelters.isEmpty()) {
            setShown(summaryCards, false);
            setShown(tabBar, false);
            setShown(victimsPanel, false);
            editButton.setDisable(true);
            message.setText("No shelters are assigned to this admin account.");
            return;
        }
        shelterPicker.getSelectionModel().selectFirst();
        changeShelter();
    }

    @FXML
    private void changeShelter() {
        int index = shelterPicker.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= shelters.size()) return;
        shelter = shelters.get(index);
        showVictims();
        refresh();
    }

    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void refresh() {
        if (shelter == null) return;
        closeForms();
        shelterName.setText(shelter.getName());
        shelterLocation.setText(shelter.getStreet() + ", ZIP " + shelter.getLocation().getZip());
        phoneNumber.setText("Phone: " + shelter.getPhone());
        availableSpaces.setText(shelter.getAvailableSpaces() + " spaces");
        totalSpaces.setText("out of " + shelter.getTotalOccupancy() + " total");
        if (shelter.getCurrentOccupancy() == 1) residentCount.setText("1 person");
        else residentCount.setText(shelter.getCurrentOccupancy() + " people");
        waterRemaining.setText(String.valueOf(shelter.getWaterCapacity()));
        resourceWater.setText(String.valueOf(shelter.getWaterCapacity()));
        resourceCapacity.setText(String.valueOf(shelter.getTotalOccupancy()));
        message.setText("");
        residentsList.getChildren().clear();
        try {
            int number = 1;
            for (ShelterResident resident : shelter.getResidents()) {
                addRow(resident, number);
                number++;
            }
            if (shelter.getUnlistedResidents() > 0) addRow(null, number);
        } catch (IOException e) {
            message.setText("Could not load the resident rows.");
            e.printStackTrace();
        }
    }

    private void addRow(ShelterResident resident, int number) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("shelterrow.fxml"));
        Parent row = loader.load();
        ShelterResidentRowController controller = loader.getController();
        controller.setResident(this, resident, number, shelter.getUnlistedResidents());
        residentsList.getChildren().add(row);
    }

    @FXML
    private void showVictims() {
        victimsToggle.setSelected(true);
        resourcesToggle.setSelected(false);
        setShown(victimsPanel, true);
        setShown(resourcesPanel, false);
        closeForms();
    }

    @FXML
    private void showResources() {
        victimsToggle.setSelected(false);
        resourcesToggle.setSelected(true);
        setShown(victimsPanel, false);
        setShown(resourcesPanel, true);
        closeForms();
    }

    @FXML
    private void closeForms() {
        setShown(residentForm, false);
        setShown(signOutForm, false);
        setShown(resourceForm, false);
        setShown(detailsForm, false);
    }

    @FXML
    private void addResidents() {
        closeForms();
        residentName.clear();
        residentAge.clear();
        residentPeople.setText("1");
        disabilityChoice.setValue("None");
        residentMessage.setText("");
        setShown(residentForm, true);
    }

    @FXML
    private void saveResident() {
        try {
            int age = -1;
            if (!residentAge.getText().isBlank()) age = Integer.parseInt(residentAge.getText().trim());
            int people = Integer.parseInt(residentPeople.getText().trim());
            ShelterResident resident = new ShelterResident(residentName.getText(), age, disabilityChoice.getValue(), people);
            if (!resident.isValid()) {
                residentMessage.setText("Enter a name, a valid age, and a positive number of people.");
                return;
            }
            if (people > shelter.getAvailableSpaces()) {
                residentMessage.setText("Not enough available spaces.");
                return;
            }
            if (!app.admitResident(shelter, resident)) {
                residentMessage.setText("Could not save the residents.");
                return;
            }
            refresh();
        } catch (NumberFormatException e) {
            residentMessage.setText("Use whole numbers for age and people.");
        }
    }

    public void showSignOut(ShelterResident resident) {
        closeForms();
        leavingResident = resident;
        signOutTitle.setText("Sign out existing residents");
        if (resident != null) signOutTitle.setText("Sign out: " + resident.getName());
        signOutPeople.setText("1");
        signOutMessage.setText("");
        setShown(signOutForm, true);
    }

    @FXML
    private void saveSignOut() {
        try {
            int people = Integer.parseInt(signOutPeople.getText().trim());
            boolean saved;
            if (leavingResident == null) saved = app.signOutUnlistedResidents(shelter, people);
            else saved = app.signOutResident(shelter, leavingResident, people);
            if (!saved) {
                signOutMessage.setText("Check the number of people. The change could not be saved.");
                return;
            }
            refresh();
        } catch (NumberFormatException e) {
            signOutMessage.setText("Enter a whole number.");
        }
    }

    @FXML
    private void editResources() {
        closeForms();
        waterField.setText(String.valueOf(shelter.getWaterCapacity()));
        capacityField.setText(String.valueOf(shelter.getTotalOccupancy()));
        resourceMessage.setText("");
        setShown(resourceForm, true);
    }

    @FXML
    private void saveResources() {
        try {
            int water = Integer.parseInt(waterField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            if (water < 0 || capacity < shelter.getCurrentOccupancy()) {
                resourceMessage.setText("Water cannot be negative. Capacity must cover the current residents.");
                return;
            }
            if (!app.updateShelterResources(shelter, water, shelter.getMedicalSupplies(),
                    shelter.getMedicalPersonnel(), capacity)) {
                resourceMessage.setText("Could not save the resources.");
                return;
            }
            refresh();
        } catch (NumberFormatException e) {
            resourceMessage.setText("Use whole numbers for water and capacity.");
        }
    }

    @FXML
    private void editDetails() {
        closeForms();
        nameField.setText(shelter.getName());
        phoneField.setText(shelter.getPhone());
        detailsMessage.setText("");
        setShown(detailsForm, true);
    }

    @FXML
    private void saveDetails() {
        if (nameField.getText().isBlank()) {
            detailsMessage.setText("Enter a shelter name.");
            return;
        }
        if (!app.updateShelterContact(shelter, nameField.getText(), phoneField.getText())) {
            detailsMessage.setText("Could not save the shelter details.");
            return;
        }
        shelterPicker.getItems().set(shelterPicker.getSelectionModel().getSelectedIndex(), shelter.getName());
        refresh();
    }
}
