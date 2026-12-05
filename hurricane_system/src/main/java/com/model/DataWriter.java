package com.model;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.UUID;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/**
 * A DataWriter class that writes to JSON files
 * @author NervResponse
 * 
 */
public class DataWriter extends DataConstants{

/**
 * Writes the list of accounts to JSON
 * @return true if successful
 */
public static boolean saveAccounts(){
    AccountList accountList = AccountList.getInstance();
    ArrayList<Account> accounts = accountList.getUsers();

    // hard coded
    //ArrayList<Account> accounts = new ArrayList<>();
    // accounts.add(new Victim("David", "dsmith@gmail.com", "Smith", "password123"));
    //accounts.add(new Volunteer("Mark", "mbryant@gmail.com", "Byrant", "password321"));
    //accounts.add(new Admin(UUID.randomUUID(),"Amy", "asmith@gmail.com", "Smith", "password123456", new ArrayList<Location>(), new ArrayList<Account>(), new ArrayList<String>(), new Location(0, 0, "32521"), new ArrayList<Shelter>(List.of(new Shelter(0, 0, null, SHELTER_STREET, null, 0))), new ArrayList<ReliefRequest>(List.of(new ReliefRequest("REQUEST_DESCRIPTION", null, null, 0))) ));
     JSONArray jsonAccounts = new JSONArray();

    //creates the JSON objects
    for(int i = 0; i < accounts.size(); i++){
        jsonAccounts.add(getAccountJSON(accounts.get(i)));
    }

    return writeJSON(jsonAccounts, ACCOUNT_FILE_NAME, ACCOUNT_TEMP_FILE_NAME, ACCOUNT_TEMP_FILE_NAME_JUNIT);
}

/**
 * Converts account to a JSONObject
 * @param account The account being written
 * @return account as a JSONObject
 */
private static JSONObject getAccountJSON(Account account) {
    JSONObject accountDetails = new JSONObject();
    accountDetails.put(ACCOUNT_USER_ID, account.getID().toString());
    accountDetails.put(ACCOUNT_FIRST_NAME, account.getFirstName());
    accountDetails.put(ACCOUNT_LAST_NAME, account.getLastName());
    accountDetails.put(ACCOUNT_EMAIL, account.getEmail());
    accountDetails.put(ACCOUNT_PASSWORD, account.getPassword());
    accountDetails.put(ACCOUNT_PHONE_NUMBER, account.getPhoneNumber());
    accountDetails.put(ACCOUNT_CURRENT_LOCATION, getLocationJSON(account.getCurrentLocation()));

    JSONArray locations = new JSONArray();

    for(Location location: account.getSavedLocations()){
        locations.add(getLocationJSON(location));
    }
    accountDetails.put(ACCOUNT_SAVED_LOCATIONS, locations);

    JSONArray savedAccounts = new JSONArray();
    
    for(UUID savedAccount: account.getSavedAccounts()){
        savedAccounts.add(savedAccount.toString());
    }
    accountDetails.put(ACCOUNT_SAVED_ACCOUNTS, savedAccounts);

    JSONArray contacts = new JSONArray();
    for(String contact: account.getEmergencyContact())
        contacts.add(contact);
    accountDetails.put(ACCOUNT_EMERGENCY_CONTACT, contacts);
    accountDetails.put(ACCOUNT_TYPE, account.getAccountType().name());

    if(account.getAccountType() == AccountType.VICTIM){
        accountDetails.put(VICTIM_PETS, ((Victim)account).hasPets());
        ArrayList<Disabilities> temp = ((Victim)account).getDisabilities();
        
        ArrayList<String> disabilites = new ArrayList<>();
        for(Disabilities d: temp){
            disabilites.add(d.name());
        }
        accountDetails.put(VICTIM_DISABILITIES, disabilites);
        
        accountDetails.put(VICTIM_ASSIGNED_RESCUER, ((Victim)account).getAssignedRescuer() != null ? ((Victim)account).getAssignedRescuer().getID().toString() : null);
    }
    else if(account.getAccountType() == AccountType.VOLUNTEER){
        ArrayList<Abilities> tempAbilities = (((Volunteer)account).getAbilities());
        ArrayList<String> abilities = new ArrayList<>();
        for(Abilities ability: tempAbilities){
            abilities.add(ability.name());
        }
        accountDetails.put(VOLUNTEER_ABILITIES, abilities);
        accountDetails.put(VOLUNTEER_CURRENT_TARGET, ((Volunteer)account).getCurrentTarget() != null ? ((Volunteer)account).getCurrentTarget().getID().toString() : null );
    }
     else if(account.getAccountType() == AccountType.ADMIN){
        JSONArray shelters = new JSONArray();
        for(UUID shelter: ((Admin)account).getShelterList())
            shelters.add(shelter.toString());
        
        accountDetails.put(ADMIN_SHELTER_LIST, shelters);

        JSONArray requests = new JSONArray();
        for(UUID request: ((Admin)account).getRequestList())
            requests.add(request.toString());
        
        accountDetails.put(ADMIN_REQUEST_LIST, requests);

    }
    return accountDetails;
}


/**
 * Writes the list of shelters to JSON
 * @return true if successful
 */
public static boolean saveShelters(){
    
    ShelterList shelterList = ShelterList.getInstance();
    ArrayList<Shelter> shelters = shelterList.getShelters();

    // hard coded
    // ArrayList<Shelter> shelters = new ArrayList<>();
    // shelters.add(new Shelter(100, 55, new Location(72.4, 82.34, "23525"), "Northeast St", new ArrayList<Capabilities>(), 5 ));
    // shelters.add(new Shelter(UUID.randomUUID(), 200, 122, new Location(84.12,65.32,"23523"), "East St", new ArrayList<Capabilities>(List.of(Capabilities.FOOD,Capabilities.WATER)), 20));

    JSONArray jsonShelters = new JSONArray();

    //creates the JSON objects
    for(int i = 0; i < shelters.size(); i++){
        jsonShelters.add(getShelterJSON(shelters.get(i)));
    }

    return writeJSON(jsonShelters, SHELTER_FILE_NAME, SHELTER_TEMP_FILE_NAME, SHELTER_TEMP_FILE_NAME_JUNIT);
}

/**
 * Converts shelter to a JSONObject
 * @param shelter The shelter being written
 * @return a JSONObject as a shelter
 */
private static JSONObject getShelterJSON(Shelter shelter){
    JSONObject shelterDetails = new JSONObject();
    shelterDetails.put(SHELTER_ID, shelter.getID().toString());
    shelterDetails.put(SHELTER_NAME, shelter.getName());
    shelterDetails.put(SHELTER_PHONE, shelter.getPhone());
    shelterDetails.put(SHELTER_MEDICAL_SUPPLIES, shelter.getMedicalSupplies());
    shelterDetails.put(SHELTER_MEDICAL_PERSONNEL, shelter.getMedicalPersonnel());
    JSONArray residents = new JSONArray();
    for (ShelterResident resident : shelter.getResidents()) {
        JSONObject entry = new JSONObject();
        entry.put("id", resident.getID().toString());
        entry.put("name", resident.getName());
        entry.put("age", resident.getAge());
        entry.put("disabilities", resident.getDisabilities());
        entry.put("people", resident.getPeople());
        residents.add(entry);
    }
    shelterDetails.put(SHELTER_RESIDENTS, residents);
    shelterDetails.put(SHELTER_TOTAL_OCCUPANCY, shelter.getTotalOccupancy());
    shelterDetails.put(SHELTER_CURRENT_OCCUPANCY, shelter.getCurrentOccupancy());
    shelterDetails.put(SHELTER_LOCATION, getLocationJSON(shelter.getLocation()));
    shelterDetails.put(SHELTER_STREET, shelter.getStreet());
    ArrayList<Capabilities> shelterCapabilities = shelter.getCapabilities();
    ArrayList<String> capabilities = new ArrayList<>();
    for(Capabilities capability: shelterCapabilities){
        capabilities.add(capability.name());
    }
    shelterDetails.put(SHELTER_CAPABILITIES, capabilities);
    shelterDetails.put(SHELTER_WATER_CAPACITY, shelter.getWaterCapacity());
    
    ArrayList<UUID> occupantList = shelter.getOccupantList();
    ArrayList<String> ids = new ArrayList<>();
    for(UUID id: occupantList){
        ids.add(id.toString());
    }
    shelterDetails.put(SHELTER_OCCUPANT_LIST, ids);
    return shelterDetails;
}

/**
 * Converts location into JSONObject
 * @param location The location being written
 * @return A location as a JSONObject
 */
private static JSONObject getLocationJSON(Location location){
    JSONObject locationDetails = new JSONObject();
    locationDetails.put(LOCATION_LONGITUDE,location.getLongitudeCoord());
    locationDetails.put(LOCATION_LATITUDE,location.getLatitudeCoord());
    locationDetails.put(LOCATION_ZIP_LOCATION, location.getZip());
    return locationDetails;
}

/**
 * Writes the list of ReliefRequests to JSON
 * @return true if successful
 */
public static boolean saveReliefRequests(){
        
    ReliefRequestList requestList  = ReliefRequestList.getInstance();
    ArrayList<ReliefRequest> requests = requestList.getRequests();

    JSONArray jsonRequests = new JSONArray();

    //creates the JSON objects
    for(int i = 0; i < requests.size(); i++){
        jsonRequests.add(getRequestJSON(requests.get(i)));
    }

    return writeJSON(jsonRequests, REQUEST_FILE_NAME, REQUEST_TEMP_FILE_NAME, REQUEST_TEMP_FILE_NAME_JUNIT);
}

/**
 * Converts relief request to JSON
 * @param request The request being written 
 * @return A request as a JSONObject
 */
private static JSONObject getRequestJSON(ReliefRequest request){
    JSONObject requestDetails = new JSONObject();
    requestDetails.put(REQUEST_ID, request.getID().toString());
    requestDetails.put(REQUESTOR_ID, request.getRequestorID() == null ? null : request.getRequestorID().toString());
    requestDetails.put(REQUEST_PRIORITY_LEVEL, request.getPriorityLevel() == null ? null : request.getPriorityLevel().name());
    requestDetails.put(REQUEST_DESCRIPTION, request.getRequestDescription());
    requestDetails.put(REQUEST_ADDRESS, request.getAddress());
    requestDetails.put(REQUEST_LOCATION, getLocationJSON(request.getLocation()));
    requestDetails.put(REQUEST_STATUS, request.getStatus().name());
    requestDetails.put(REQUEST_VICTIM_COUNT, request.getVictimCount());
    ArrayList<Abilities> tempAbilities = request.getWantedAbilities();
    ArrayList<String> abilities = new ArrayList<>();
    for(Abilities ability: tempAbilities){
        abilities.add(ability.name());
    }
    requestDetails.put(REQUEST_WANTED_ABILITIES, abilities);
    return requestDetails;
}

// Keep the test fixture files separate from the runtime JSON files.
private static boolean writeJSON(JSONArray data, String fileName, String tempName, String testTempName) {
    String tempPath = getFileWritingPath(tempName, testTempName);
    try {
        try (FileWriter writer = new FileWriter(tempPath)) {
            writer.write(data.toJSONString());
        }
        if (!isJUnitTest()) Files.copy(Path.of(tempPath), Path.of(fileName), StandardCopyOption.REPLACE_EXISTING);
        return true;
    } catch (IOException e) {
        e.printStackTrace();
        return false;
    }
}

private static String getFileWritingPath(String PATH_NAME, String JUNIT_PATH_NAME) {
		try {
			if(isJUnitTest()){
				URI url = DataWriter.class.getResource(JUNIT_PATH_NAME).toURI();
				return url.getPath();
			} else {
				return PATH_NAME;
			}
		} catch(Exception e){
			System.out.println("Difficulty getting resource path");
			return "";
		}
	}


//  public static void main(String[] args) {
//     saveReliefRequests();
//     saveAccounts();
//     saveShelters();
// }
}
