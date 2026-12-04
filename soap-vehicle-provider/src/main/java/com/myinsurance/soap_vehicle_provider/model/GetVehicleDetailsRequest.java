package com.myinsurance.soap_vehicle_provider.model;

import com.myinsurance.soap_vehicle_provider.exception.InvalidVinException;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

//Maps to <xsd:element name="getVehicleDetailsRequest"> -> vehicle.xsd
@XmlRootElement(name = "getVehicleDetailsRequest", namespace = "http://myinsurance.com/VehicleService/schema")
//Map fields directly
@XmlAccessorType(XmlAccessType.FIELD)
//Define element order
@XmlType(
    name      = "",
    namespace = "http://myinsurance.com/VehicleService/schema",
    propOrder = { "vin" }
)
public class GetVehicleDetailsRequest {
    
    //does the mapping to vin xml
    @XmlElement(name = "vin", namespace = "http://myinsurance.com/VehicleService/schema", required = true)
    private String vin;
    
    //constructor empty JAXB
    public GetVehicleDetailsRequest(){
    }
    
    //constructor
    public GetVehicleDetailsRequest(String vin){ 
        this.vin = vin; 
    }
    
    //setters
    public void setVin(String vin){
        if (vin==null || !vin.matches("^[A-HJ-NPR-Z0-9]{17}$")) {
            throw new InvalidVinException("VIN must contain exactly 17 alpharethmetic digits (excluding I, O, Q)");
        }
        this.vin = vin;
    }
    
    //getters
    public String getVin(){
        return vin;
    }

}
