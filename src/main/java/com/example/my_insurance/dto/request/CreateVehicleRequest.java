package com.example.my_insurance.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;

public class CreateVehicleRequest {
    //what i want the frontend request to give me
    
    @NotBlank(message = "Registration Number is required")
    @Size(max =20, message = "Registration Number cannot be longer than 20 characters")
    @Pattern(
        regexp = "^[ABEZHIKMNOPTYX]{3}-?\\d{4}$",
        message = "Registration number must contain exactly 3 allowed Greek letters, followed by 4 digits"
    )
    private String registrationNumber;
    
    @NotBlank(message = "VIN is required")
    @Pattern(
        regexp = "^[A-HJ-NPR-Z0-9]{17}$", 
        message = "VIN must contain exactly 17 alpharethmetic digits (excluding I, O, Q)"
    )
    private String vin;
    
    @NotBlank(message = "Manufacturer is required")
    @Size(max =50, message = "Manufacturer cannot be longer than 50 characters")
    private String manufacturer;
    
    @NotBlank(message = "Model is required")
    @Size(max =50, message = "Model cannot be longer than 50 characters")
    private String model;
    
    @NotNull(message = "Manufacturing Year is required")
    @Min(value = 1885, message = "Manufacturing year cannot be before 1885")
    private Integer manufacturingYear;
    
    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must greater than 0")
    private Long clientId;

    //constructor
    public CreateVehicleRequest(String registrationNumber, String vin, String manufacturer, 
                   String model, int manufacturingYear, Long clientId){
        this.registrationNumber = registrationNumber;
        this.vin = vin;
        this.manufacturer = manufacturer;
        this.model = model;
        this.manufacturingYear = manufacturingYear;
        this.clientId = clientId;
    }
    
    //JPA constructor
    protected CreateVehicleRequest(){   
    }

    //setters
    public void setRegistrationNumber(String registrationNumber){
        //tags do the check on @Valid
        this.registrationNumber = registrationNumber; 
    }
    
    public void setVIN(String vin){
        //tags do the check on @Valid
        this.vin = vin;
    }
    
    public void setManufacturer(String manufacturer){
        //tags do the check on @Valid
        this.manufacturer = manufacturer;
    }
    
    public void setModel(String model){
        //tags do the check on @Valid
        this.model = model;
    }
    
    public void setManufacturingYear(int manufacturingYear){
        //tags do the check on @Valid
        this.manufacturingYear = manufacturingYear;
    }
    
    public void setClient(Long clientId){
        //tags do the check on @Valid
        this.clientId = clientId;
    }
        
    //getters
    
    public String getRegistrationNumber(){
        return registrationNumber; 
    }
    
    public String getVIN(){
        return vin; 
    }
    
    public String getManufacturer(){
        return manufacturer; 
    }
    
    public String getModel(){
        return model; 
    }
    
    public int getManufacturingYear(){
        return manufacturingYear; 
    }
    
    public Long getClientId(){
        return clientId; 
    }
}
