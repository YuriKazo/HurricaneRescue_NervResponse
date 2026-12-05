package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.ChoiceDialog;

import javafx.scene.Node;
import javafx.scene.shape.Rectangle;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;

public class CreateRRController {
    @FXML private TextField txt_first_name, txt_last_name, txt_age, txt_phone_number, txt_email;
    @FXML private TextField txt_address, txt_city, txt_zipcode, txt_additional_note;
    @FXML private ComboBox<String> txt_disabilities;
    @FXML private TextArea txt_description;
    @FXML private Label lbl_error, lbl_people_pets;
    private int people = 1;
    private int pets;


    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;

    @FXML private Button navRRButton;

    @FXML
    public void initialize() {
<<<<<<< HEAD
        initializeNavBar();
=======
        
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
>>>>>>> main

        txt_disabilities.getItems().addAll("None", "Blind", "Deaf", "Paralysis", "Mental");
        txt_disabilities.setValue("None");
        // Keep the editable field inside the rounded dropdown at every width.
        Rectangle disabilityClip = new Rectangle();
        disabilityClip.widthProperty().bind(txt_disabilities.widthProperty());
        disabilityClip.heightProperty().bind(txt_disabilities.heightProperty());
        disabilityClip.arcWidthProperty().bind(txt_disabilities.heightProperty());
        disabilityClip.arcHeightProperty().bind(txt_disabilities.heightProperty());
        txt_disabilities.setClip(disabilityClip);
        Account account = ReliefApplication.getInstance().viewAccount();
        if (account != null) {
            txt_first_name.setText(account.getFirstName());
            txt_last_name.setText(account.getLastName());
            txt_phone_number.setText(account.getPhoneNumber());
            txt_email.setText(account.getEmail());
        }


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
        /*if (Session.getRole() == AccountType.VICTIM) {
            App.setRoot("createreliefrequest");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            App.setRoot("findrequest");
        } */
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
    private void addPersonPet() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Person", "Person", "Pet");
        dialog.setTitle("Add Person/Pet");
        dialog.setHeaderText("Who else needs help?");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;
        if (result.get().equals("Pet")) pets++; else people++;
        lbl_people_pets.setText("People: " + people + "    Pets: " + pets);
    }

    @FXML
    private void submitRequest() {
        lbl_error.setText("");
        ReliefApplication app = ReliefApplication.getInstance();
        /*if (!(app.viewAccount() instanceof Victim)) {
            lbl_error.setText("Please log in with a victim account to submit a request.");
            return;
        }*/
        String zip = txt_zipcode.getText().trim();
        if (!zip.matches("\\d{5}")) {
            lbl_error.setText("Enter a 5-digit ZIP code. An exact street address is optional.");
            return;
        }
        String age = txt_age.getText().trim();
        if (!age.isEmpty() && !age.matches("\\d{1,3}")) {
            lbl_error.setText("Age must be a number, or leave it blank.");
            return;
        }
        ArrayList<Disabilities> disabilities = readDisabilities();
        if (disabilities == null) return;
        ArrayList<Abilities> abilities = new ArrayList<>();
        PriorityLevel priority = PriorityLevel.MEDIUM;
        if (!disabilities.isEmpty()) {
            abilities.add(Abilities.MEDICAL_ASSISTANCE);
            priority = PriorityLevel.HIGH;
        }
        String description = txt_description.getText().trim();
        if (description.isEmpty()) description = "Assistance needed.";
        if (!txt_additional_note.getText().isBlank()) description += "\nNote: " + txt_additional_note.getText().trim();
        description += "\nPeople: " + people + ". Pets: " + pets + ".";
        String contact = (txt_first_name.getText() + " " + txt_last_name.getText()).trim();
        if (!contact.isBlank()) description += "\nContact: " + contact;
        if (!txt_phone_number.getText().isBlank()) description += "\nPhone: " + txt_phone_number.getText().trim();
        if (!txt_email.getText().isBlank()) description += "\nEmail: " + txt_email.getText().trim();
        if (!age.isEmpty()) description += "\nAge: " + age;
        if (!app.submitReliefRequest(description, priority, people, abilities, requestAddress(), zip)) {
            lbl_error.setText("Unable to save the request. Check that the json folder is writable.");
            return;
        }
        if (app.viewAccount() != null){
            Victim victim = (Victim) app.viewAccount();
            victim.getDisabilities().clear();
            victim.getDisabilities().addAll(disabilities);
            victim.setPets(pets > 0);
            app.saveAccount(victim.getID());
            
            try {
                App.setRoot("viewrequestvictim");
            } catch (IOException e) {
                lbl_error.setText("Your request was saved, but the request screen could not open.");
            }
        } else {
            try {
                App.setRoot("createreliefrequest");
                lbl_error.setText("Your request was saved");
            } catch (IOException e) {
                lbl_error.setText("Your request was saved");
            }
        }
    }

    private String requestAddress() {
        String address = txt_address.getText().trim();
        String city = txt_city.getText().trim();
        if (!city.isEmpty()) address += (address.isEmpty() ? "" : ", ") + city;
        if (!address.isEmpty()) address += ", ";
        return address + "ZIP " + txt_zipcode.getText().trim();
    }

    private ArrayList<Disabilities> readDisabilities() {
        ArrayList<Disabilities> result = new ArrayList<>();
        String text = txt_disabilities.getEditor().getText().trim();
        if (text.isEmpty() || text.equalsIgnoreCase("None")) return result;
        for (String word : text.split(",")) {
            try {
                Disabilities disability = Disabilities.valueOf(word.trim().toUpperCase(java.util.Locale.ROOT));
                if (!result.contains(disability)) result.add(disability);
            } catch (IllegalArgumentException e) {
                lbl_error.setText("Choose None by itself, or Blind, Deaf, Paralysis, Mental (separated by commas).");
                return null;
            }
        }
        return result;
    }
}
