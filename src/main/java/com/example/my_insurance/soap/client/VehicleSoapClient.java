package com.example.my_insurance.soap.client;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.SoapFaultClientException;

import com.example.my_insurance.soap.model.GetVehicleDetailsRequest;
import com.example.my_insurance.soap.model.GetVehicleDetailsResponse;

@Component
public class VehicleSoapClient {

    //instead of Service we put a WebTemplate that finds the wserver and serializes/deserializes the XMLs
    private final WebServiceTemplate webServiceTemplate;

    public VehicleSoapClient(WebServiceTemplate vehicleWebServiceTemplate){
        this.webServiceTemplate = vehicleWebServiceTemplate;
    }
    
    public GetVehicleDetailsResponse getVehicleDetails(String vin){

        GetVehicleDetailsRequest request = new GetVehicleDetailsRequest(vin);
        
        /*The try-catch returns null and i get empty response in rest
        try{
            return (GetVehicleDetailsResponse) webServiceTemplate.marshalSendAndReceive(request);
        } catch (SoapFaultClientException e) {
            System.out.println("SOAP Fault: " + e.getFaultStringOrReason());
            return null;
        }*/
        return (GetVehicleDetailsResponse) webServiceTemplate.marshalSendAndReceive(request);
    }
}
