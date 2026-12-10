package org.paymentflow.paymentflow.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.paymentflow.paymentflow.model.User;

public class UserFormRegister {
    @NotBlank(message = "Enter name")
    @Size(max = 100, message = "Name can contain max 30 characters.")
    private String name;

    @NotBlank(message = "Enter lastname")
    @Size(max = 100, message = "lastname can contain max 30 characters.")
    private String lastName;

    @NotBlank(message = "Enter email")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Enter password")
    @Size(max = 100, message = "Password can contain max 50 characters.")
    private String password;

    @NotBlank(message = "Confirm password")
    @Size(max = 100, message = "Confirm password can contain max 50 characters.")
    private String confirmPassword;

    public UserFormRegister(){}

    public static UserFormRegister form (User user){
        UserFormRegister form = new UserFormRegister();
        form.setName(form.getName());
        form.setLastName(form.getLastName());
        form.setEmail(form.getEmail());
        form.setPassword(form.getPassword());
        form.setConfirmPassword(form.getConfirmPassword());

        return form;
    }

    public String getName() {
        return name;
    }
    public String getLastName() {
        return lastName;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
