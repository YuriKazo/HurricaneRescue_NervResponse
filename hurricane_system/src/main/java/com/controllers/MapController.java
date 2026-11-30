package com.controllers;

import java.io.IOException;

import javafx.scene.Node;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapTools;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.scene.web.WebView;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import com.relief.App;
import com.model.*;

import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.beans.binding.Bindings;


public class MapController {
    @FXML private WebView webView;
    @FXML private Label mapStatus;
    @FXML private TextField startAddress, endAddress;
    @FXML private Button searchButton, routeButton, sheltersButton, reloadButton;
    private final ObjectMapper json = new ObjectMapper();
    private List<Map<String, Object>> markers = List.of();
    private List<double[]> routePoints = List.of();
    private boolean mapReady;
    private Task<?> activeTask;


    @FXML private VBox navHomeBox, navMapBox, navRRBox, navLoginBox, navSignUpBox, navViewRequestsBox, navFindShelterBox, navLogOutBox, navProfileBox, navMySheltersBox;

    @FXML private Button navRRButton;

    @FXML
    public void initialize() {
        initializeMap();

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

    private void initializeMap() {
        webView.getEngine().getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                try {
                    mapReady = Boolean.TRUE.equals(webView.getEngine().executeScript(
                            "typeof window.showLocations === 'function' && window.mapReady === true"));
                    if (!mapReady) {
                        mapStatus.setText("Map library could not load. Check your internet connection and click Reload map.");
                        return;
                    }
                    renderMap();
                    if (activeTask == null) mapStatus.setText("Map ready. Search an address, draw a route, or view shelters.");
                } catch (RuntimeException ex) {
                    mapStatus.setText("Could not display the map. Check your connection and click Reload map.");
                }
            } else if (state == Worker.State.FAILED) {
                mapReady = false;
                mapStatus.setText("Could not load the map page. Click Reload map to retry.");
            }
        });
        showShelters();
        reloadMap();
    }

    @FXML
    private void reloadMap() {
        mapReady = false;
        mapStatus.setText("Loading map…");
        var page = MapController.class.getResource("/com/relief/map.html");
        if (page == null) {
            mapStatus.setText("Map resource /com/relief/map.html is missing.");
            return;
        }
        webView.getEngine().load(page.toExternalForm());
    }

    @FXML
    private void searchAddress() {
        if (startAddress.getText().isBlank()) {
            mapStatus.setText("Enter a starting address, including city, state, and ZIP.");
            return;
        }
        showAddressOnMap(new Address(startAddress.getText().trim(), "", "", ""));
    }

    @FXML
    private void findRoute() {
        if (startAddress.getText().isBlank() || endAddress.getText().isBlank()) {
            mapStatus.setText("Enter both addresses, including city, state, and ZIP.");
            return;
        }
        showRouteOnMap(new Address(startAddress.getText().trim(), "", "", ""),
                new Address(endAddress.getText().trim(), "", "", ""));
    }

    /** Display existing shelter coordinates without requiring a geocoding request. */
    @FXML
    private void showShelters() {
        cancelPendingRequest();
        List<Map<String, Object>> shelters = new ArrayList<>();
        try {
            for (Shelter shelter : ShelterList.getInstance().getShelters()) {
                Location location = shelter.getLocation();
                if (location == null) continue;
                double lat = location.getLatitudeCoord(), lon = location.getLongitudeCoord();
                if (!Double.isFinite(lat) || !Double.isFinite(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180) continue;
                shelters.add(marker(lat, lon, shelter.getStreet() + " (" + location.getZip() + ") — "
                        + shelter.getCurrentOccupancy() + "/" + shelter.getTotalOccupancy() + " occupied"));
            }
            markers = shelters;
            routePoints = List.of();
            renderMap();
            mapStatus.setText(shelters.size() + " shelter locations shown.");
        } catch (RuntimeException ex) {
            mapStatus.setText("Could not read shelters. Run the app from the project root containing json/.");
        }
    }

    public void showAddressOnMap(Address address) {
        showAddressesOnMap(new Address[]{address});
    }

    public void showAddressesOnMap(Address[] addresses) {
        if (addresses == null || addresses.length == 0)
            throw new IllegalArgumentException("Provide at least one address.");
        runMapTask(() -> {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Address address : addresses) {
                Coordinates coords = MapTools.getInstance().getCoordinates(address);
                result.add(marker(coords.getLatitude(), coords.getLongitude(), address.toString()));
            }
            return result;
        }, result -> {
            markers = result;
            routePoints = List.of();
            renderMap();
        });
    }

    public void showRouteOnMap(Address start, Address end) {
        runMapTask(() -> MapTools.getInstance().getDrivingRoute(start, end), route -> {
            markers = List.of(
                    marker(route.getStartingLocation().getLatitudeCoord(), route.getStartingLocation().getLongitudeCoord(), start.toString()),
                    marker(route.getEndingLocation().getLatitudeCoord(), route.getEndingLocation().getLongitudeCoord(), end.toString()));
            routePoints = route.getRoutePoints().stream()
                    .map(point -> new double[]{point.getLatitude(), point.getLongitude()}).toList();
            renderMap();
        });
    }

    private Map<String, Object> marker(double latitude, double longitude, String label) {
        return Map.of("latitude", latitude, "longitude", longitude, "address", label);
    }

    /** Serialize data as JSON so quotes, backslashes and newlines stay safe in JavaScript. */
    private void renderMap() {
        if (!mapReady) return;
        try {
            webView.getEngine().executeScript("window.showLocations(" + json.writeValueAsString(markers) + ");");
            webView.getEngine().executeScript("window.showRoute(" + json.writeValueAsString(routePoints) + ");");
        } catch (Exception ex) {
            mapStatus.setText("Could not draw the map. Click Reload map to retry.");
        }
    }

    private <T> void runMapTask(Callable<T> work, Consumer<T> onSuccess) {
        cancelPendingRequest();
        Task<T> task = new Task<>() {
            @Override protected T call() throws Exception { return work.call(); }
        };
        activeTask = task;
        setBusy(true);
        mapStatus.setText("Looking up map data…");
        task.setOnSucceeded(event -> {
            if (activeTask != task) return;
            activeTask = null;
            setBusy(false);
            mapStatus.setText(mapReady ? "Map updated." : "Data ready. Waiting for map; click Reload map if needed.");
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            if (activeTask != task) return;
            activeTask = null;
            setBusy(false);
            mapStatus.setText(task.getException().getMessage());
        });
        Thread worker = new Thread(task, "map-api");
        worker.setDaemon(true);
        worker.start();
    }

    private void cancelPendingRequest() {
        if (activeTask != null) activeTask.cancel(true);
        activeTask = null;
        setBusy(false);
    }

    private void setBusy(boolean busy) {
        searchButton.setDisable(busy);
        routeButton.setDisable(busy);
    }

    private void bindVisible(Node node, BooleanBinding condition) {
        node.visibleProperty().bind(condition);
        node.managedProperty().bind(condition);
    }


    @FXML
    private void goToHome() throws IOException {
        cancelPendingRequest();
        App.setRoot("home");
    }

    @FXML
    private void goToMap() throws IOException {
        //Button that does nothing
    }

    @FXML
    private void goToReliefRequest() throws IOException {
        if (Session.getRole() == AccountType.VICTIM || Session.getRole() == null) {
            cancelPendingRequest();
            App.setRoot("createreliefrequest");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            cancelPendingRequest();
            App.setRoot("findrequest");
        }
    }

    @FXML
    private void goToLogin() throws IOException {
        cancelPendingRequest();
        App.setRoot("login");
    }

    @FXML
    private void goToSignUp() throws IOException {
        cancelPendingRequest();
        App.setRoot("signupselection");
    }

    @FXML
    private void goToViewRequest() throws IOException {
        if (Session.getRole() == AccountType.VICTIM) {
            cancelPendingRequest();
            App.setRoot("viewrequestvictim");
        } else if (Session.getRole() == AccountType.VOLUNTEER) {
            cancelPendingRequest();
            App.setRoot("viewrequestvolunteer");
        }
    }

    @FXML
    private void goToFindShelter() throws IOException {
        cancelPendingRequest();
        App.setRoot("findshelters");
    }

    @FXML
    private void goToMyShelters() throws IOException {
        cancelPendingRequest();
        App.setRoot("my_shelters");
    }

    @FXML
    private void logOut() throws IOException {
        cancelPendingRequest();
        ReliefApplication app = ReliefApplication.getInstance();
        app.logout();
        Session.setRole(null);
    }

    @FXML 
    private void goToProfile() throws IOException {
        cancelPendingRequest();
        App.setRoot("profile");
    }

}
