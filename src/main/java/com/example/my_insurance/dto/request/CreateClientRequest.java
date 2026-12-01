package com.example.my_insurance.dto.request;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreateClientRequest {
    //what i want the frontend request to give me
    
    @NotBlank(message = "Last Name is required")
    @Size(max =50, message = "Last Name cannot be longer than 100 characters")
    private String lastName;
    
    @NotBlank(message = "First Name is required")
    @Size(max =50, message = "First Name cannot be longer than 100 characters")
    private String firstName;
    
    @NotBlank(message = "VAT is required")
    @Pattern(regexp = "\\d{9}", message = "VAT must contain exactly 9 digits")
    private String vat;
    
    @NotBlank(message = "Email is required")
    @Size(max =100, message = "Email cannot be longer than 100 characters")
    @Email(message = "Email must be in a correct format")
    private String email;
    
    @NotBlank(message = "Phone is required")
    @Pattern(
        regexp = "^\\+[1-9]\\d{6,14}$",
        message = "Phone must be in a correct format"
    )
    private String phone;
    
     //constructor
    public CreateClientRequest(String lastName, String firstName, String vat,String email, String phone){
        this.lastName = lastName;
        this.firstName = firstName;
        this.vat = vat;
        this.email = email;
        this.phone = phone;
    }
    
    //JPA constructor
    protected CreateClientRequest() {
    }
    
    //setters
    public void setLastName(String lastName){
        //tags do the check on @Valid
        this.lastName = lastName; 
    }
    
    public void setFirstName(String firstName){
        //tags do the check on @Valid
        this.firstName = firstName;
    }
    
    public void setVat(String vat){
        //tags do the check on @Valid
        this.vat = vat;
    }
    
    public void setEmail(String email){
        //tags do the check on @Valid
        this.email = email;
    }
    
    public void setPhone(String phone){
        //tags do the check on @Valid
        this.phone = phone;
    }
        
    //getters
    
    public String getLastName(){
        return lastName; 
    }
    
    public String getFirstName(){
        return firstName; 
    }
    
    public String getVat(){
        return vat; 
    }
    
    public String getEmail(){
        return email; 
    }
    
    public String getPhone(){
        return phone; 
    }
}
