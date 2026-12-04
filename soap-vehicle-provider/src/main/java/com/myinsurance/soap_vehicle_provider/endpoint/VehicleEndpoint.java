package com.myinsurance.soap_vehicle_provider.endpoint;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.myinsurance.soap_vehicle_provider.model.GetVehicleDetailsRequest;
import com.myinsurance.soap_vehicle_provider.model.GetVehicleDetailsResponse;
import com.myinsurance.soap_vehicle_provider.service.VehicleService;

@Endpoint
public class VehicleEndpoint {
    
    private static final String NAMESPACE_URI = "http://myinsurance.com/VehicleService/schema";
    
    /*LIKE CONTROLLER*/
    private final VehicleService vehicleService;
    
    //constructor
    public VehicleEndpoint(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }
    
    /*LIKE CONTROLLER - END*/
    
    //incoming XML element name
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getVehicleDetailsRequest")
    @ResponsePayload
    public GetVehicleDetailsResponse getVehicleDetails(
                                        @RequestPayload GetVehicleDetailsRequest request){
        
        if(request==null) {
            throw new IllegalArgumentException("Invalid request");
        }
        return  vehicleService.getVehicleByVin(request.getVin());
    }
}
