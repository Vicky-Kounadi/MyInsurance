package com.example.my_insurance.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreatePolicyRequest {
    //what i want the frontend request to give me

    @Size(max =100, message = "Description cannot be longer than 100 characters")
    private String description;
    
    @NotNull(message = "Start Date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End Date is required")
    private LocalDate endDate;
    
    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must greater than 0")
    private Long clientId;
    
    @NotNull(message = "Vehicle ID is required")
    @Positive(message = "Vehicle ID must greater than 0")
    private Long vehicleId;
    
    @NotNull(message = "Product ID is required")
    @Positive(message = "Product ID must greater than 0")
    private Long productId;
    
    //constructor
    public CreatePolicyRequest(String description, LocalDate startDate, LocalDate endDate, 
                           Long clientId, Long vehicleId, Long productId){
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.clientId = clientId;
        this.vehicleId = vehicleId;
        this.productId = productId;
    }

    //jpa constructor
    public CreatePolicyRequest(){ 
    }
    
    //setters
    public void setDescription(String description){
        this.description = description; 
    }

    public void setStartDate(LocalDate startDate){
        if(startDate==null || startDate.compareTo(LocalDate.now()) <0){
            throw new IllegalArgumentException("Start date cannot be older than " + LocalDate.now());
        }
        this.startDate = startDate;
    }
    
    public void setEndDate(LocalDate endDate){
        if(startDate==null || endDate==null || endDate.compareTo(startDate) <= 0){
            throw new IllegalArgumentException("End date must be after the Start date " + startDate);
        }
        this.endDate = endDate;
    }
    
    //reffered
    public void setClientId(Long clientId){
        this.clientId = clientId; 
    }
    
    public void setProductId(Long productId){
        this.productId = productId; 
    }
    
    public void setVehicleId(Long vehicleId){
        this.vehicleId = vehicleId; 
    }
    
    
    //getters
    public String getDescription(){
        return description; 
    }
    
    public LocalDate getStartDate(){
        return startDate; 
    }
    
    public LocalDate getEndDate(){
        return endDate; 
    }
    
    //referred
    public Long getClientId(){
        return clientId;  
    }
    
    public Long getProductId(){
        return productId; 
    }
    
    public Long getVehicleId(){
        return vehicleId; 
    }
    

}