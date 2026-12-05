package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;
import javafx.scene.Node;
import javafx.geometry.Insets;

import com.relief.App;
import com.location.Address;
import com.location.Coordinates;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.beans.binding.Bindings;

public class FindShelterController {

    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;

    @FXML private VBox shelterContainer;

    @FXML private Button navRRButton;

    @FXML private CheckBox checkFood, checkWater, checkAllowsPets, checkMedicalAssistance, checkVetCare;

    @FXML private Label errorLabel;

    @FXML private TextField streetAddress, city, state, zipCode;

    @FXML private Button filterButton;

    private ReliefApplication reliefApplication = ReliefApplication.getInstance();
    @FXML
    public void initialize() {
<<<<<<< HEAD
        initializeNavBar();
    }

    private void initializeNavBar() {
=======
>>>>>>> main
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
        if (Session.getRole() == AccountType.VICTIM) {
            App.setRoot("viewrequestvictim");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            App.setRoot("viewrequestvolunteer");
        }
    }

    @FXML
    private void goToFindShelter() throws IOException {
        //button that does nothing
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
 
    @FXML
    void filterShelters(ActionEvent event) {
        shelterContainer.getChildren().clear();
        errorLabel.setText("");
        ArrayList<Capabilities> capabilties = new ArrayList<>();
        if (checkFood.isSelected()) capabilties.add(Capabilities.FOOD);
        if (checkWater.isSelected()) capabilties.add(Capabilities.WATER);
        if (checkAllowsPets.isSelected()) capabilties.add(Capabilities.PETS_ALLOWED);
        if (checkMedicalAssistance.isSelected()) capabilties.add(Capabilities.MEDICAL_ASSISTANCE);
        if (checkVetCare.isSelected()) capabilties.add(Capabilities.VETERINARY_CARE);

        if (streetAddress.getText().isBlank() ||
            city.getText().isBlank() ||
            state.getText().isBlank() ||
            zipCode.getText().isBlank()){
                errorLabel.setText("Please fill in all required fields");
                return;
            }
        
        try{
            Address address = new Address(streetAddress.getText(), city.getText(), state.getText(), zipCode.getText());
            if(address.getCoordinates() == null){
                errorLabel.setText("Invalid Address Information");
            }

            Coordinates coordinates = address.getCoordinates();
            Location location = new Location(coordinates.getLongitude(), coordinates.getLatitude(), zipCode.getText());
            ArrayList<ShelterDistance> shelters = reliefApplication.viewSuitableShelters(0, capabilties, location );

            if (shelters == null || shelters.isEmpty()) {
                Label noShelters = new Label("No shelters found, try requesting less capabilties.");
                noShelters.setStyle("-fx-font-size: 24px;");
                noShelters.setPadding(new Insets(100,0,0,100));
                shelterContainer.getChildren().add(noShelters);
            }
            else
            for(ShelterDistance shelterDistance : shelters){
                Shelter shelter = shelterDistance.shelter();
                HBox hbox = new HBox();
                Label street = new Label(shelter.getStreet());
                street.setPrefWidth(250);
                Label occupancy = new Label(String.valueOf(shelter.getCurrentOccupancy()) + "/" + String.valueOf(shelter.getTotalOccupancy()));
                occupancy.setPrefWidth(150);
                hbox.getChildren().add(street);
                hbox.getChildren().add(occupancy);

                String shelterCapabilties = shelter.getCapabilities().stream()
                        .map(capability -> 
                            Arrays.stream(capability.name().split("_"))
                                .map(word -> word.charAt(0) + word.substring(1).toLowerCase())
                                .collect(Collectors.joining(" ")))
                                .collect(Collectors.joining(", "));
                Label capabiltiesLabel = new Label(shelterCapabilties);
                capabiltiesLabel.setPrefWidth(400);
                hbox.getChildren().add(capabiltiesLabel);

                double distanceMiles = shelterDistance.distance() / 1609.344;
                Label distanceLabel = new Label(String.format("%.1f miles", distanceMiles));
                hbox.getChildren().add(distanceLabel);

                
                hbox.getStyleClass().add("shelter-card");
                shelterContainer.getChildren().add(hbox);
            }
            

        } catch(Exception e){
            System.err.println(e);
            
        }
    }
}