package com.myinsurance.soap_vehicle_provider.exception;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

//the problem is caused by the client
@SoapFault(faultCode = FaultCode.CLIENT)
public class InvalidVinException extends RuntimeException{
    //constructor
    public InvalidVinException(String message) {
        super(message);
    }
}
