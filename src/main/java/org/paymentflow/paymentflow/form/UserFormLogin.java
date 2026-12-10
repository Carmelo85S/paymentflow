package org.paymentflow.paymentflow.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserFormLogin {

    @NotBlank(message = "Enter email")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Enter password")
    @Size(max = 100, message = "Password can contain max 100 characters.")
    private String password;

    public UserFormLogin(){}

    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password;
    }

}
