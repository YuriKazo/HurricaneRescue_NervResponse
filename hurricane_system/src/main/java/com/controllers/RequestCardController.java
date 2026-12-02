package com.controllers;

import java.io.IOException;
import java.net.URL;

import com.model.Abilities;
import com.model.ReliefRequest;
import com.model.Status;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class RequestCardController {
    @FXML private VBox card, detailsBox;
    @FXML private Label lbl_location, lbl_status, lbl_priority, lbl_description, lbl_people;
    @FXML private FlowPane abilitiesContainer;
    @FXML private Button viewButton, acceptButton, completeButton;
    private Runnable acceptAction;
    private Runnable completeAction;

    public static VBox create(ReliefRequest request, Runnable onAccept, Runnable onComplete) throws IOException {
        URL layout = RequestCardController.class.getResource("/com/relief/requestcard.fxml");
        if (layout == null) throw new IOException("Missing requestcard.fxml");
        FXMLLoader loader = new FXMLLoader(layout);
        VBox card = loader.load();
        RequestCardController controller = loader.getController();
        controller.showRequest(request, onAccept, onComplete);
        return card;
    }

    private void showRequest(ReliefRequest request, Runnable onAccept, Runnable onComplete) {
        acceptAction = onAccept;
        completeAction = onComplete;
        lbl_location.setText(request.getLocationText());
        lbl_description.setText(request.getRequestDescription());
        lbl_priority.setText(request.getPriorityLevel() == null ? "Unknown" : request.getPriorityLevel().name());
        lbl_people.setText("People needing help: " + request.getVictimCount());
        String color = "status-pending";
        String status = "Pending";
        if (request.getStatus() == Status.COMPLETED) {
            color = "status-completed";
            status = "Completed";
        } else if (request.getStatus() == Status.ACCEPTED || request.getStatus() == Status.INPROGRESS) {
            color = "status-in-progress";
            status = "In Progress";
        }
        lbl_status.setText(status);
        lbl_status.getStyleClass().add(color);
        if (request.getWantedAbilities() == null || request.getWantedAbilities().isEmpty()) {
            abilitiesContainer.getChildren().add(new Label("None"));
        } else {
            for (Abilities ability : request.getWantedAbilities()) {
                Label tag = new Label(ability.name().replace('_', ' '));
                tag.getStyleClass().add("ability-tag");
                abilitiesContainer.getChildren().add(tag);
            }
        }
        acceptButton.setVisible(onAccept != null);
        acceptButton.setManaged(onAccept != null);
        completeButton.setVisible(onComplete != null);
        completeButton.setManaged(onComplete != null);
        detailsBox.setVisible(false);
        detailsBox.setManaged(false);
    }

    @FXML
    private void toggleDetails() {
        boolean open = !detailsBox.isVisible();
        detailsBox.setVisible(open);
        detailsBox.setManaged(open);
        viewButton.setText(open ? "Close" : "View");
        card.getStyleClass().setAll(open ? "request-card-expanded" : "request-row");
    }

    @FXML
    private void acceptRequest() {
        if (acceptAction != null) acceptAction.run();
    }

    @FXML
    private void completeRequest() {
        if (completeAction != null) completeAction.run();
    }
}
