//Blueprint: https://github.com/ZamirOsmenaj/soap-bookservice/blob/main/springboot/spring-book-client/src/main/java/com/bookservice/springclient/config/WebServiceClientConfig.java

package com.example.my_insurance.soap.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

import com.example.my_insurance.soap.model.GetVehicleDetailsRequest;
import com.example.my_insurance.soap.model.GetVehicleDetailsResponse;

import org.springframework.context.annotation.Configuration;

@Configuration
public class WebServiceClientConfig {
    //takes it from application.properties
    @Value("${vehicle.soap.uri}")
    private String vehicleSoapUri;

    //JAXB turns Java object into XML matching my XSD
    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        
        //which Java classes it must know how to serialize/deserialize.
        marshaller.setClassesToBeBound(
            GetVehicleDetailsRequest.class,
            GetVehicleDetailsResponse.class
        );
        return marshaller;
    }

   
    @Bean
    public WebServiceTemplate webServiceTemplate(Jaxb2Marshaller marshaller) {
        WebServiceTemplate template = new WebServiceTemplate();
        
        template.setMarshaller(marshaller);
        template.setUnmarshaller(marshaller);
        
        //tells it where to send requests
        template.setDefaultUri(vehicleSoapUri);
        
        return template;
    }
}
