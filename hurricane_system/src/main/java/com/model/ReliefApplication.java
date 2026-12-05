package com.model;

import java.util.ArrayList;
import java.util.UUID;

/**
 * The main entry point (facade) into the hurricane relief model. It is a singleton
 * that coordinates the account, shelter, and relief request lists, keeps track of
 * who is currently logged in, and enforces role based permissions.
 * @author NervResponse
 */
public class ReliefApplication {
	private static ReliefApplication reliefApplication;
	private AccountList accountList;
	private ShelterList shelterList;
	private ReliefRequestList reliefRequestList;
	private Account currentAccount;
	private HurricaneList hurricaneList;
	private Shelter currentShelter;
	private ReliefRequest currentRequest;
	private boolean adminFlag;
	private boolean volunteerFlag;
	private Hurricane activeHurricane;
	private AccountType typeSelection; 

	/**
	 * Creates the application and loads the account, shelter, and relief request lists.
	 */
	private ReliefApplication() {
		accountList = AccountList.getInstance();
		shelterList = ShelterList.getInstance();
		reliefRequestList = ReliefRequestList.getInstance();
		hurricaneList = HurricaneList.getInstance();
	}

	/**
	 * Gets the one instance of the application creating it the first time it is called
	 * @return The single ReliefApplication instance
	 */
	public static ReliefApplication getInstance() {
		if (reliefApplication == null) {
			reliefApplication = new ReliefApplication();
		}

		return reliefApplication;
	}

	/**
	 * Checks whether an account is currently logged in
	 * @return true if someone is logged in, false otherwise
	 */
	private boolean isLoggedIn() {
		return currentAccount != null;
	}

	/**
	 * Creates a new relief request at the logged in user's current location and saves it.
	 * Does nothing if no one is logged in.
	 * @param description A description of the help that is needed
	 * @param level How urgent the request is
	 * @param victimCount The number of people the request is for
	 * @param wantedAbilities The abilities a volunteer should have to help
	 */
	public void makeRequest(String description, PriorityLevel level, int victimCount, ArrayList<Abilities> wantedAbilities) {
		if (!isLoggedIn()) return;

		if (reliefRequestList.addReliefRequest(description, level, currentAccount.getCurrentLocation(), victimCount, currentAccount.getID(), wantedAbilities)) {
			reliefRequestList.saveReliefRequest();
		}
	}

    // A typed address/area and ZIP are enough. No geocoding is needed to ask for help.
    public boolean submitReliefRequest(String description, PriorityLevel priority, int people,
            ArrayList<Abilities> abilities, String address, String zip) {
		if (currentAccount != null) {
			if (!(currentAccount instanceof Victim) || description == null || description.isBlank()
					|| priority == null || zip == null || !zip.matches("\\d{5}") || people < 1) return false;
			ReliefRequest request = new ReliefRequest(description.trim(), priority,
					new Location(0, 0, zip), people, currentAccount.getID(),
					abilities == null ? new ArrayList<>() : new ArrayList<>(abilities));
			request.setAddress(address);
			reliefRequestList.getRequests().add(request);
			if (reliefRequestList.saveReliefRequest()) return true;
			reliefRequestList.getRequests().remove(request);
			return false;
		}
		else {
			if ( description == null || description.isBlank()
					|| priority == null || zip == null || !zip.matches("\\d{5}") || people < 1) return false;
			ReliefRequest request = new ReliefRequest(description.trim(), priority,
					new Location(0, 0, zip), people,
					abilities == null ? new ArrayList<>() : new ArrayList<>(abilities));
			request.setAddress(address);
			reliefRequestList.getRequests().add(request);
			if (reliefRequestList.saveReliefRequest()) return true;
			reliefRequestList.getRequests().remove(request);
			return false;
		}
    }

    public ArrayList<ReliefRequest> getAllRequests() {
        if (!isLoggedIn()) return new ArrayList<>();
        return new ArrayList<>(reliefRequestList.getRequests());
    }

    public ArrayList<ReliefRequest> getMyRequests() {
        ArrayList<ReliefRequest> result = new ArrayList<>();
        if (!isLoggedIn()) return result;
        for (ReliefRequest request : reliefRequestList.getRequests()) {
            if (currentAccount.getID().equals(request.getRequestorID())) result.add(request);
            else if (currentAccount instanceof Volunteer) {
                ReliefRequest target = ((Volunteer) currentAccount).getCurrentTarget();
                if (target != null && target.getID().equals(request.getID())) result.add(request);
            }
        }
        return result;
    }

    public boolean completeOwnRequest(UUID id) {
        ReliefRequest request = reliefRequestList.getReliefRequest(id);
        if (!(currentAccount instanceof Victim) || request == null
                || !currentAccount.getID().equals(request.getRequestorID())) return false;
        Status previous = request.getStatus();
        request.markComplete();
        if (!reliefRequestList.saveReliefRequest()) {
            request.changeRequestStatus(previous);
            return false;
        }
        for (Account account : accountList.getUsers()) {
            if (account instanceof Volunteer) {
                Volunteer volunteer = (Volunteer) account;
                if (volunteer.getCurrentTarget() != null && volunteer.getCurrentTarget().getID().equals(id))
                    volunteer.setCurrentTarget(null);
            }
        }
        ((Victim) currentAccount).setAssignedRescuer(null);
        accountList.saveAccount();
        return true;
    }

	/**
	 * Logs in the account matching the given email and password and records whether
	 * it is an admin or a volunteer
	 * @param email The email of the account
	 * @param passWord The password of the account
	 * @return true if the login succeeded, false if no account matched
	 */
	public boolean login(String email, String passWord) {
		Account account = accountList.getAccount(email, passWord);
		if (account == null) return false;

		currentAccount = account;
		adminFlag = account instanceof Admin;
		volunteerFlag = account instanceof Volunteer;
		return true;
	}

	/**
	 * Logs out the current account and clears the current shelter, current request,
	 * and role flags
	 */
	public void logout() {
		currentAccount = null;
		currentShelter = null;
		currentRequest = null;
		adminFlag = false;
		volunteerFlag = false;
	}

	/**
	 * Adds a disability to the logged in victim's account and saves it.
	 * Does nothing if the current account is not a victim.
	 * @param disability The disability to register
	 */
	public void registerDisabilities(Disabilities disability) {
		if (currentAccount instanceof Victim) {
			((Victim) currentAccount).setDisabilities(disability);
			accountList.saveAccount();
		}
	}

	/**
	 * Marks that the logged in victim has pets and saves the account.
	 * Does nothing if the current account is not a victim.
	 */
	public void registerPets() {
		if (currentAccount instanceof Victim) {
			((Victim) currentAccount).setPets(true);
			accountList.saveAccount();
		}
	}

	/**
	 * Creates a new account and returns it
	 * @param fN The first name of the new user
	 * @param lN The last name of the new user
	 * @param email The email of the new user
	 * @param pW The password of the new user
	 * @param pN The phone number of the new user
	 * @return The newly created account, or null if it could not be created
	 */
	public Account createAccount(String fN, String lN, String email, String pW, String pN, AccountType type) {
		if (!accountList.addUser(fN, lN, email, pW, pN, type)) return null;

		return accountList.getAccount(email, pW);
	}
	
	/**
	 * Updates the current location of the logged in account
	 * @param location The account's new location
	 */
	public void updateLocation(Location location){
		currentAccount.setLocation(location);
	}

	/**
	 * Used by the front end to select what type of account is registered
	 * @param type provides the type of account
	 */
	public void accountTypeSelect (AccountType type){
		this.typeSelection = type;
	}

	/**
	 * Used by the front end to select what type of account is registered
	 * @return
	 */
	public AccountType getTypeSelection() {
		return this.typeSelection; 
	}

	/**
	 * Marks the current relief request complete for the logged in account.
	 * Volunteers are not allowed to do this and are shown a permission denied message.
	 */
	public void markComplete() {
		if (currentAccount instanceof Volunteer) {
			System.out.println("Permission denied: the volunteer role does not have permission to complete relief requests.");
			return;
		}

		if (currentAccount instanceof Victim) {
			((Victim) currentAccount).markComplete();
		} else if (currentAccount instanceof Volunteer) {
			((Volunteer) currentAccount).markComplete(); 
		}
	}

	/**
	 * Marks the given relief request complete for the logged in account and saves the
	 * change. Volunteers are not allowed to do this and are shown a permission denied message.
	 * @param requestID The id of the request to mark complete
	 */
	public void markComplete(UUID requestID) {
		if (currentAccount instanceof Volunteer) {
			System.out.println("Permission denied: the volunteer role does not have permission to complete relief requests.");
			return;
		}

		if (currentAccount instanceof Victim) {
			((Victim) currentAccount).markComplete(requestID);
		} else if (currentAccount instanceof Volunteer) {
			((Volunteer) currentAccount).markComplete(requestID);
		}

		if (currentRequest != null) {
			currentRequest.markComplete();
			reliefRequestList.saveReliefRequest();
		}
	}

	/**
	 * Gets the hurricane that is currently active
	 * @return The active hurricane
	 */
	public Hurricane viewHurricane() {
		try {
		Hurricane activeHurricane = hurricaneList.getNearestHurricane(currentAccount.getCurrentLocation().getZip());
		return activeHurricane;
	} catch (Exception e) {
		return hurricaneList.getHurricanes().get(0);
	}
	}

	/**
	 * Looks up an account by its id
	 * @param id The id of the account
	 * @return The matching account, or null if there is none
	 */
	public Account viewAccount(UUID id) {
		return accountList.getAccount(id);
	}

	/**
	 * Gets the account that is currently logged in
	 * @return The current account, or null if no one is logged in
	 */
	public Account viewAccount() {
		return currentAccount;
	}

	/**
	 * Gets the shelters in a zip code
	 * @param zipCode The zip code to search
	 * @return The shelters in that zip code, or null if there are none
	 */
	public ArrayList<Shelter> viewShelters(int zipCode) {
		return shelterList.getShelters(zipCode);
	}

	/**
	 * Finds the closest shelter to the current user that has room for the given number
	 * of people and has all of the needed capabilities
	 * @param victimCount The number of people who need space
	 * @param capabilities The capabilities the shelter must have
	 * @return The nearest suitable shelter, or null if none was found
	 */
	public Shelter viewNearestSuitableShelter(int victimCount, ArrayList<Capabilities> capabilities){
		return shelterList.getNearestShelter(currentAccount.getCurrentLocation(), shelterList.getSuitableShelters(victimCount, capabilities));
	}

	/**
	 * Gets all suitable shelters based on avaliable space and wanted capabilties, sorted by nearest shelter
	 * @param victimCount The number of people who need space
	 * @param capabilties The capabilties the shelter must have
	 * @param location The location used to determine distance from a shelter to that location
	 * @return The suitable shelters ordered by nearest to furtherest, or null if no suitable shelters
	 */
	public ArrayList<ShelterDistance> viewSuitableShelters(int victimCount, ArrayList<Capabilities> capabilties, Location location){
		ArrayList<Shelter> shelters = shelterList.getSuitableShelters(victimCount, capabilties);
		return shelterList.sortByNearest(location, shelters);
	}

	/**
	 * Gets the relief requests that belong to the logged in user
	 * @return A list of the user's relief requests
	 */
	public ArrayList<ReliefRequest> viewUSerReliefRequest() {
		return reliefRequestList.getUserReliefRequests(currentAccount.getID());
	}

	/**
	 * Looks up a shelter by its id
	 * @param id The id of the shelter
	 * @return The matching shelter, or null if there is none
	 */
	public Shelter viewShelter(UUID id) {
		return shelterList.getShelter(id);
	}

	/**
	 * Gets the ids of the shelters managed by the logged in admin
	 * @return The admin's shelter ids, or null if the current account is not an admin
	 */
	public ArrayList<UUID> viewMyShelters() {
		if (!adminFlag) return null;
		ArrayList<UUID> toReturn = new ArrayList<>();
		if (currentAccount instanceof Admin) {
			toReturn = ((Admin) currentAccount).getShelterList();
		}
		return toReturn;
	}

	/**
	 * Saves the accounts to file if an account with the given id exists
	 * @param id The id of the account
	 */
	public void saveAccount(UUID id) {
		if (accountList.getAccount(id) == null) return;

		accountList.saveAccount();
	}

	/**
	 * Gets the available relief requests. Volunteers get them ranked by how well the
	 * requests match their abilities and distance; everyone else gets them unranked.
	 * @return A list of ranked requests
	 */
	public ArrayList<RankedRequest> viewRequests(){
        if (!isLoggedIn()) return new ArrayList<>();
		if(currentAccount.getAccountType() != AccountType.VOLUNTEER){
			ArrayList<RankedRequest> rankedRequests = new ArrayList<>();
			for(ReliefRequest request: reliefRequestList.getReliefRequest())
				rankedRequests.add(new RankedRequest(request));
			return rankedRequests;
		}
		return reliefRequestList.matchRequests(((Volunteer)currentAccount).getAbilities(), currentAccount.getCurrentLocation());
	}

	/**
	 * Removes an account. Admins can remove any account, and everyone else can only
	 * remove their own. If the logged in user removes themselves they are logged out.
	 * @param id The id of the account to remove
	 */
	public void removeAccount(UUID id) {
		if (!isLoggedIn()) return;

		// admins can remove anyone; everyone else can only remove themselves
		if (!adminFlag && !currentAccount.getID().equals(id)) return;

		if (accountList.removeAccount(id) && currentAccount.getID().equals(id)) {
			logout();
		}
	}

	/**
	 * Adds a phone number to the logged in account's contacts and saves the account
	 * @param phone The phone number to add
	 */
	public void makeContact(int phone) {
		if (!isLoggedIn()) return;

		currentAccount.makeContact(phone);
		accountList.saveAccount();
	}

	/**
	 * Removes a phone number from the logged in account's contacts and saves the account
	 * @param phone The phone number to remove
	 */
	public void removeContact(int phone) {
		if (!isLoggedIn()) return;

		currentAccount.removeContact(phone);
		accountList.saveAccount();
	}

	/**
	 * Gets the nearest relief request for a volunteer
	 * @param id The id of the volunteer's account
	 * @return The nearest request, or null if the account is not a volunteer
	 */
	public ReliefRequest getNearestRequest(UUID id) {
		Account account = accountList.getAccount(id);

		if (account instanceof Volunteer) {
			return ((Volunteer) account).getNearestRequest();
		}
		return null;
	}

	/**
	 * Gets the contact information of an account. Only volunteers can view it.
	 * @param account The account whose contact information is wanted
	 * @return The contact information, or an empty string if the current user is not a volunteer
	 */
	public String getContact(Account account) {
		if (currentAccount instanceof Volunteer) {
			return ((Volunteer) currentAccount).getContact(account);
		}
		return "";
	}

	/**
	 * Gets the relief requests that have not been accepted yet
	 * @return A list of available relief requests
	 */
	public ArrayList<ReliefRequest> getAvailableRequests() {
		return reliefRequestList.getReliefRequest();
	}

	/**
	 * Updates how many people are in a shelter and saves it. Admin only.
	 * @param shelterID The id of the shelter
	 * @param occupancy The new current occupancy
	 */
	public void updateOccupancy(UUID shelterID, int occupancy) {
		if (!adminFlag) return;

		((Admin) currentAccount).updateOccupancy(shelterID, occupancy);
		shelterList.saveShelter();
	}

	/**
	 * Creates a new shelter and adds it to the logged in admin's shelters. Admin only.
	 * @param longitude The longitude of the shelter
	 * @param latittude The latitude of the shelter
	 * @param zip The zip code of the shelter
	 * @param street The street address of the shelter
	 * @return The id of the new shelter, or null if the current account is not an admin
	 */
	public UUID makeShelter(double longitude, double latittude, String zip, String street) {
		if (!adminFlag) return null; 

		UUID id = shelterList.addShelter(longitude, latittude, zip, street);
		((Admin) currentAccount).addShelter(id);
		return id; 
	}

	/**
	 * Updates the maximum number of people a shelter can hold and saves it. Admin only.
	 * @param shelterID The id of the shelter
	 * @param totalOccupancy The new maximum occupancy
	 */
	public void updateTotalOccupancy(UUID shelterID, int totalOccupancy) {
		if (!adminFlag) return;

		((Admin) currentAccount).updateTotalOccupancy(shelterID, totalOccupancy);
		shelterList.saveShelter();
	}

	/**
	 * Changes the status of the current relief request and saves it
	 * @param status The new status
	 */
	public void changeRequestStatus(Status status) {
		if (currentRequest == null) return;

		currentRequest.changeRequestStatus(status);
		reliefRequestList.saveReliefRequest();
	}

	/**
	 * Changes the priority of the current relief request and saves it
	 * @param level The new priority level
	 */
	public void changePriority(PriorityLevel level) {
		if (currentRequest == null) return;

		currentRequest.changePriority(level);
		reliefRequestList.saveReliefRequest();
	}

	/**
	 * Lets a volunteer accept a relief request, making it the current request and
	 * setting its status to accepted. Volunteer only.
	 * @param id The id of the request to accept
	 */
    public boolean acceptRequest(UUID id) {
        if (!(currentAccount instanceof Volunteer)) return false;
        ReliefRequest request = reliefRequestList.getReliefRequest(id);
        Volunteer volunteer = (Volunteer) currentAccount;
        if (request == null || request.getStatus() != Status.NOT_ACCEPTED) return false;
        if (volunteer.getCurrentTarget() != null
                && volunteer.getCurrentTarget().getStatus() != Status.COMPLETED) return false;
        request.changeRequestStatus(Status.ACCEPTED);
        if (!reliefRequestList.saveReliefRequest()) {
            request.changeRequestStatus(Status.NOT_ACCEPTED);
            return false;
        }
        currentRequest = request;
        volunteer.setCurrentTarget(request);
        Account requestor = accountList.getAccount(request.getRequestorID());
        if (requestor instanceof Victim) ((Victim) requestor).setAssignedRescuer(volunteer);
        accountList.saveAccount();
        return true;
    }

    // Use the actual shelter object so duplicate legacy IDs cannot update another row.
    private boolean managesShelter(Shelter shelter) {
        return currentAccount instanceof Admin && shelter != null
                && shelterList.getShelters().contains(shelter)
                && ((Admin) currentAccount).getShelterList().contains(shelter.getID());
    }

    public ArrayList<Shelter> getManagedShelters() {
        ArrayList<Shelter> result = new ArrayList<>();
        for (Shelter shelter : shelterList.getShelters()) if (managesShelter(shelter)) result.add(shelter);
        return result;
    }

    public boolean admitResident(Shelter shelter, ShelterResident resident) {
        if (!managesShelter(shelter)) return false;
        // addResident records the details, then uses Shelter.addOccupant to update the count and save.
        return shelter.addResident(resident);
    }

    public boolean signOutResident(Shelter shelter, ShelterResident resident, int people) {
        if (!managesShelter(shelter) || resident == null || !shelter.getResidents().contains(resident)
                || people < 1 || people > resident.getPeople()) return false;
        int oldPeople = resident.getPeople();
        int oldOccupancy = shelter.getCurrentOccupancy();
        int index = shelter.getResidents().indexOf(resident);
        int occupantIndex = shelter.getOccupantList().indexOf(resident.getID());
        resident.setPeople(oldPeople - people);
        if (resident.getPeople() == 0) {
            shelter.getResidents().remove(resident);
            shelter.getOccupantList().remove(resident.getID());
        }
        shelter.setCurrentOccupancy(oldOccupancy - people);
        if (shelterList.saveShelter()) return true;
        resident.setPeople(oldPeople);
        if (!shelter.getResidents().contains(resident)) shelter.getResidents().add(index, resident);
        if (occupantIndex >= 0 && !shelter.getOccupantList().contains(resident.getID()))
            shelter.getOccupantList().add(occupantIndex, resident.getID());
        shelter.setCurrentOccupancy(oldOccupancy);
        return false;
    }

    public boolean signOutUnlistedResidents(Shelter shelter, int people) {
        if (!managesShelter(shelter) || people < 1 || people > shelter.getUnlistedResidents()) return false;
        int previous = shelter.getCurrentOccupancy();
        shelter.setCurrentOccupancy(previous - people);
        if (shelterList.saveShelter()) return true;
        shelter.setCurrentOccupancy(previous);
        return false;
    }

    public boolean updateShelterResources(Shelter shelter, int water, int supplies, int personnel, int capacity) {
        if (!managesShelter(shelter) || water < 0 || supplies < -1 || personnel < -1
                || capacity < shelter.getCurrentOccupancy()) return false;
        int oldWater = shelter.getWaterCapacity();
        int oldSupplies = shelter.getMedicalSupplies();
        int oldPersonnel = shelter.getMedicalPersonnel();
        int oldCapacity = shelter.getTotalOccupancy();
        shelter.setWaterCapacity(water);
        shelter.setMedicalSupplies(supplies);
        shelter.setMedicalPersonnel(personnel);
        shelter.setTotalOccupancy(capacity);
        if (shelterList.saveShelter()) return true;
        shelter.setWaterCapacity(oldWater);
        shelter.setMedicalSupplies(oldSupplies);
        shelter.setMedicalPersonnel(oldPersonnel);
        shelter.setTotalOccupancy(oldCapacity);
        return false;
    }

    public boolean updateShelterContact(Shelter shelter, String name, String phone) {
        if (!managesShelter(shelter) || name == null || name.isBlank()) return false;
        String oldName = shelter.getName();
        String oldPhone = shelter.getPhone();
        shelter.setName(name);
        shelter.setPhone(phone);
        if (shelterList.saveShelter()) return true;
        shelter.setName(oldName);
        shelter.setPhone(oldPhone);
        return false;
    }

	/**
	 * Updates how much water a shelter has left and saves it. Admin only.
	 * @param id The id of the shelter
	 * @param water The new amount of water
	 */
	public void updateWaterLeft(UUID id, int water) {
		if (!adminFlag) return;

		((Admin) currentAccount).updateWaterLeft(id, water);
		shelterList.saveShelter();
	}

}