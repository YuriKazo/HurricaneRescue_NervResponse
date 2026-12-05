package com.controllers;

import com.model.ShelterResident;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ShelterResidentRowController {
    @FXML private Label rowNumber, rowName, rowDisabilities, rowAge, rowPeople;
    private MySheltersController page;
    private ShelterResident resident;

    public void setResident(MySheltersController page, ShelterResident resident, int number, int existingPeople) {
        this.page = page;
        this.resident = resident;
        rowNumber.setText(String.valueOf(number));
        if (resident == null) {
            rowName.setText("Existing residents");
            rowDisabilities.setText("—");
            rowAge.setText("—");
            rowPeople.setText(String.valueOf(existingPeople));
        } else {
            rowName.setText(resident.getName());
            rowDisabilities.setText(resident.getDisabilities());
            rowAge.setText("—");
            if (resident.getAge() >= 0) rowAge.setText(String.valueOf(resident.getAge()));
            rowPeople.setText(String.valueOf(resident.getPeople()));
        }
    }

    @FXML
    private void signOut() {
        page.showSignOut(resident);
    }
}
