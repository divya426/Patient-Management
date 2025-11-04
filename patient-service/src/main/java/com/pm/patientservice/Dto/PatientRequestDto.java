package com.pm.patientservice.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PatientRequestDto {



    @NotBlank
    @Size(max=100, message = "Name cannot exceed 100 characters")
    private String name;


    @NotBlank(message="Address is required")
    private String  address;

    @NotBlank
    @Email(message="Emial should be valid")
    private String email;

    @NotBlank(message="Date of Birth is required")
    private String dateOfBirth;

    @NotBlank(message="Registered date is required")
    private String registrationDate;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

}
