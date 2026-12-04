//Blueprint: https://github.com/ZamirOsmenaj/soap-bookservice/blob/main/springboot/spring-book-server/src/main/java/com/bookservice/springserver/config/WebServiceConfig.java

package com.myinsurance.soap_vehicle_provider.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
//Bean to expose xsd
import org.springframework.core.io.ClassPathResource;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;


@EnableWs
@Configuration
public class WebServiceConfig{

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext applicationContext) {

        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "VehicleService")
    public SimpleWsdl11Definition vehicleWsdl() {
        SimpleWsdl11Definition definition = new SimpleWsdl11Definition();
        definition.setWsdl(new ClassPathResource("wsdl/VehicleService.wsdl"));
        return definition;
    }

    //Bean to expose xsd
    @Bean(name = "vehicle")
    public XsdSchema vehicleSchema() {
        return new SimpleXsdSchema(new ClassPathResource("wsdl/xsd/vehicle.xsd"));
    }

}
