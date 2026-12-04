package com.myinsurance.soap_vehicle_provider.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import java.time.Year;

import com.myinsurance.soap_vehicle_provider.exception.InvalidVinException;

//Maps to <xsd:element name="getVehicleDetailsResponse"> -> vehicle.xsd
@XmlRootElement(name = "getVehicleDetailsResponse", namespace = "http://myinsurance.com/VehicleService/schema")
//Map fields directly
@XmlAccessorType(XmlAccessType.FIELD)
//Define element order
@XmlType(
    name      = "",
    namespace = "http://myinsurance.com/VehicleService/schema",
    propOrder = { "found", "vin", "manufacturer", "model", "year"}
)
public class GetVehicleDetailsResponse {
    
    //does the mapping to vin xml
    @XmlElement(name = "found", namespace = "http://myinsurance.com/VehicleService/schema", required = true)
    private boolean found;
    
    @XmlElement(name = "vin", namespace = "http://myinsurance.com/VehicleService/schema", required = false)
    private String vin;
    
    @XmlElement(name = "manufacturer", namespace = "http://myinsurance.com/VehicleService/schema", required = false)
    private String manufacturer;
    
    @XmlElement(name = "model", namespace = "http://myinsurance.com/VehicleService/schema", required = false)
    private String model;
    
    @XmlElement(name = "year", namespace = "http://myinsurance.com/VehicleService/schema", required = false)
    private Integer year;
    
    //constructor empty JAXB
    public GetVehicleDetailsResponse(){
    }
    
    //constructor
    public GetVehicleDetailsResponse(String vin, String manufacturer, String model, Integer year){
        this.found = true;
        this.vin = vin;
        this.manufacturer = manufacturer;
        this.model = model;
        this.year = year;
    }
    
    //setters
    public void setFound(boolean found){
        this.found = found;
    }
    
    public void setVin(String vin){
        if (vin==null || !vin.matches("^[A-HJ-NPR-Z0-9]{17}$")) {
            throw new InvalidVinException("VIN must contain exactly 17 alpharethmetic digits (excluding I, O, Q)");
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
    
    public void setYear(Integer year){
        if(year <1885){
            throw new IllegalArgumentException("Manufacturing Year cannot be older than 1885");
        }
        else if (year > Year.now().getValue()){
            throw new IllegalArgumentException("Manufacturing Year cannot be after " + Year.now().getValue());
        }
        this.year = year;
    }
        
    //getters
    public boolean getFound(){
        return found; 
    }
    
    public String getVin(){
        return vin; 
    }
    
    public String getManufacturer(){
        return manufacturer; 
    }
    
    public String getModel(){
        return model; 
    }
    
    public Integer getYear(){
        return year; 
    }

}
