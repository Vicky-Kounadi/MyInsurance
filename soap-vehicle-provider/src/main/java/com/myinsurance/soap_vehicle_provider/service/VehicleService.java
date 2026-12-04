package com.myinsurance.soap_vehicle_provider.service;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

import com.myinsurance.soap_vehicle_provider.exception.InvalidVinException;
import com.myinsurance.soap_vehicle_provider.model.GetVehicleDetailsResponse;

@Service
public class VehicleService {
    
    /*i use GetVehicleDetailsResponse objects directly instead of creating a 
    separate Vehicle entity. 
    The SOAP provider is a standalone application and only needs
    to showcase how we retrieve vehicle details by VIN.
    In a production system, the DB model and SOAP response DTO would normally  
    be kept separate.*/
        
    //MY "DATABASE" -> vin is the id i search by
    private final Map<String, GetVehicleDetailsResponse> myVehicles = new HashMap<>();
    
    //Make 3 vehicles as responses and put them in DB
    @PostConstruct //will populate my DB as soon as Spring starts, no need to call service
    public void makeMyDatabase(){
        GetVehicleDetailsResponse v= null;
        v = new GetVehicleDetailsResponse("VEH00000000000001", "SYM", "Symphony", 2015);
        myVehicles.put(v.getVin(), v);
        
        v = new GetVehicleDetailsResponse("VEH00000000000002", "Opel", "Agila", 2004);
        myVehicles.put(v.getVin(), v);
        
        v = new GetVehicleDetailsResponse("VEH00000000000003", "SYM", "VF 125", 2010);
        myVehicles.put(v.getVin(), v);
    }
    
    ///in case we dont find the vehicle use this
    public GetVehicleDetailsResponse returnNotFoundResponse(){
        GetVehicleDetailsResponse notFoundResponse = new GetVehicleDetailsResponse(null, null, null, null);
        notFoundResponse.setFound(false);
        return notFoundResponse;
    }
    
    public GetVehicleDetailsResponse getVehicleByVin(String vin){
        if(vin==null || !vin.matches("^[A-HJ-NPR-Z0-9]{17}$")) {
            throw new InvalidVinException("VIN must contain exactly 17 alpharethmetic digits (excluding I, O, Q)");
        }
        GetVehicleDetailsResponse resp= myVehicles.get(vin);
        
        if(resp ==null){
            return returnNotFoundResponse();
        }
        return resp;
    }
    
    
    
    
    
}
