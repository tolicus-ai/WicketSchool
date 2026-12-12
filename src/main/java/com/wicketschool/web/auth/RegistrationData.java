package com.wicketschool.web.auth;

import java.io.Serializable;

/**
 * Form bean of the registration form. A {@code CompoundPropertyModel} binds each form component to
 * the property with the same name as its wicket:id (e.g. {@code "email"} -> {@code getEmail()/setEmail()}).
 */
public class RegistrationData implements Serializable {

    private String username;
    private String displayName;
    private String email;
    private String password;
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    /** Removes the passwords, so they are not kept in the session with the page. */
    public void clearPasswords() {
        password = null;
        confirmPassword = null;
    }
}
