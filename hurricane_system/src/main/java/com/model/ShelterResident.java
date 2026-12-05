package com.model;

import java.util.UUID;

// A recorded person or household staying in a shelter.
public class ShelterResident {
    private UUID id;
    private String name;
    private int age;
    private String disabilities;
    private int people;

    public ShelterResident(String name, int age, String disabilities, int people) {
        this(UUID.randomUUID(), name, age, disabilities, people);
    }

    public ShelterResident(UUID id, String name, int age, String disabilities, int people) {
        this.id = id;
        this.name = name == null ? "" : name.trim();
        this.age = age;
        this.disabilities = disabilities == null || disabilities.isBlank() ? "None" : disabilities.trim();
        this.people = people;
    }

    public boolean isValid() {
        if (id == null || name.isBlank() || people < 1 || age < -1 || age > 130) return false;
        if (disabilities.equalsIgnoreCase("None")) return true;
        for (String value : disabilities.split(",")) {
            try { Disabilities.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT)); }
            catch (IllegalArgumentException e) { return false; }
        }
        return true;
    }

    public UUID getID() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getDisabilities() { return disabilities; }
    public int getPeople() { return people; }
    public void setPeople(int people) { this.people = people; }
}
