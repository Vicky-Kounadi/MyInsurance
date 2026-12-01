package com.example.my_insurance.entity;

import java.time.Year;
import jakarta.persistence.*;

@Entity
@Table(name="vehicle")
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="vehicle_id")
    private Long vehicleId;
    
    @Column(name="registration_number", nullable=false, unique=true, length = 20)
    private String registrationNumber;
    
    @Column(name="vin", nullable=false, unique=true, length = 17)
    private String vin;
    
    @Column(name="manufacturer", nullable=false, length = 50)
    private String manufacturer;
    
    @Column(name="model", nullable=false, length = 50)
    private String model;
    
    @Column(name="manufacturing_year", nullable=false)
    private int manufacturingYear;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="client_id", nullable=false)
    private Client client;

    //constructor
    public Vehicle(String registrationNumber, String vin, String manufacturer, 
                   String model, int manufacturingYear, Client client){
        this.registrationNumber = registrationNumber;
        this.vin = vin;
        this.manufacturer = manufacturer;
        this.model = model;
        this.manufacturingYear = manufacturingYear;
        this.client = client;
    }
    
    //JPA constructor
    protected Vehicle(){   
    }

    //setters
    public void setVehicleId(Long vehicleId){
        if (vehicleId==null) {
            throw new IllegalArgumentException("vehicleId cannot be blank");
        }
        this.vehicleId = vehicleId; 
    }
    
    public void setRegistrationNumber(String registrationNumber){
        if (registrationNumber==null || !registrationNumber.matches("^[ABEZHIKMNOPTYX]{3}-?\\d{4}$")) {
            throw new IllegalArgumentException("Registration number must contain exactly 3 allowed Greek letters, followed by 4 digits");
        }
        this.registrationNumber = registrationNumber; 
    }
    
    public void setVIN(String vin){
        if (vin==null || !vin.matches("^[A-HJ-NPR-Z0-9]{17}$")) {
            throw new IllegalArgumentException("VIN must contain exactly 17 alpharethmetic digits (excluding I, O, Q)");
        }
        this.vin = vin;
    }
    
    public void setManufacturer(String manufacturer){
        if (manufacturer==null || manufacturer.isBlank()) {
            throw new IllegalArgumentException("Manufacturer cannot be blank");
        }
        this.manufacturer = manufacturer;
    }
    
    public void setModel(String model){
        if (model==null || model.isBlank()) {
            throw new IllegalArgumentException("Model cannot be blank");
        }
        this.model = model;
    }
    
    public void setManufacturingYear(int manufacturingYear){
        if(manufacturingYear <1885){
            throw new IllegalArgumentException("Manufacturing Year cannot be older than 1885");
        }
        else if (manufacturingYear > Year.now().getValue()){
            throw new IllegalArgumentException("Manufacturing Year cannot be after " + Year.now().getValue());
        }
        this.manufacturingYear = manufacturingYear;
    }
    
    public void setClient(Client client){
        if(client==null){
            throw new IllegalArgumentException("Client cannot be null");
        }
        this.client = client;
    }
        
    //getters
    public Long getVehicleId(){
        return vehicleId; 
    }
    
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
    
    public Client getClient(){
        return client; 
    }
    
    //object tostring
    @Override
    public String toString() {
        return "Vehicle => {" +
                "id='" + vehicleId + '\'' +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", vin='" + vin + '\'' +
                ", manufacturer='" + manufacturer + '\'' +
                ", model='" + model + '\'' +  
                ", manufacturingYear='" + manufacturingYear + '\'' + '\n'+
                ", " + client + '\'' +                 
                "}"
                ;
    }
    
    //equals and hashcode
        
    //methods
}

