package com.controllers;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import com.model.AccountType;

public class Session {
    private static final ObjectProperty<AccountType> AccountTypeProperty = new SimpleObjectProperty<>(null);

    public static ObjectProperty<AccountType> roleProperty() { return AccountTypeProperty; }
    public static AccountType getRole() { return AccountTypeProperty.get(); }
    public static void setRole(AccountType r) { AccountTypeProperty.set(r); }
    public static void logout() { AccountTypeProperty.set(null); }

    public static BooleanBinding isRole(AccountType r) { return AccountTypeProperty.isEqualTo(r); }
    public static BooleanBinding loggedIn() { return AccountTypeProperty.isEqualTo(AccountType.VICTIM).or(AccountTypeProperty.isEqualTo(AccountType.VOLUNTEER)).or(AccountTypeProperty.isEqualTo(AccountType.ADMIN)); }
}
