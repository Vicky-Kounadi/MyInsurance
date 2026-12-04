package com.myinsurance.soap_vehicle_provider.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

//Maps to <xsd:element name="getVehicleDetailsResponse"> -> vehicle.xsd
@XmlRootElement(name = "getVehicleDetailsResponse", namespace = "http://myinsurance.com/VehicleService/schema")
//Map fields directly
@XmlAccessorType(XmlAccessType.FIELD)
//Define element order
@XmlType(
    name      = "",
    namespace = "http://myinsurance.com/VehicleService/schema",
    propOrder = {"errorCode", "errorMessage"}
)
public class InvalidVinFault {
    
    //does the mapping to vin xml
    @XmlElement(name = "errorCode", namespace = "http://myinsurance.com/VehicleService/schema", required = true)
    private String errorCode;
    
    @XmlElement(name = "errorMessage", namespace = "http://myinsurance.com/VehicleService/schema", required = true)
    private String errorMessage;
   
    //constructor empty JAXB
    public InvalidVinFault(){
    }
    
    //constructor
    public InvalidVinFault(String errorCode, String errorMessage){
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    
    //setters
    public void setErrorCode(String errorCode){
        if (errorCode==null) {
            throw new IllegalArgumentException("Wrongly set errorCode");
        }
        this.errorCode = errorCode;
    }
    
    public void setErrorMessage(String errorMessage){
        if (errorMessage==null) {
            throw new IllegalArgumentException("Wrongly set errorMessage");
        }
        this.errorMessage = errorMessage;
    }
    
    //getters
    public String getErrorCode(){
        return errorCode; 
    }
    
    public String getErrorMessage(){
        return errorMessage; 
    }

}
