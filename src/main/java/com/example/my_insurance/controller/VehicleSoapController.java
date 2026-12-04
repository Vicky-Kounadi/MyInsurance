package com.example.my_insurance.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.my_insurance.dto.response.PolicyResponse;
import com.example.my_insurance.soap.client.VehicleSoapClient;
import com.example.my_insurance.soap.model.GetVehicleDetailsResponse;

@RestController 
@RequestMapping("/soap/vehicles")
public class VehicleSoapController {
    
    //i dont need a service, i need to use my client
    private final VehicleSoapClient vehicleSoapClient;

    //constructor
    public VehicleSoapController(VehicleSoapClient vehicleSoapClient) {
        this.vehicleSoapClient = vehicleSoapClient;
    }
    
    //GET VEHICLE DETAILS BY VIN BY PROVIODER
    @GetMapping("/{vin}") //I need parameter- add in URL
    public GetVehicleDetailsResponse getVehicleDetails(
                                                @PathVariable String vin){

        return vehicleSoapClient.getVehicleDetails(vin);
    }
    
}
