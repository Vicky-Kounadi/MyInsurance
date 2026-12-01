package com.example.my_insurance.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateProductRequest {
    //what i want the frontend request to give me
    
    @NotBlank(message = "Product Code is required")
    @Size(max =10, message = "Product Code cannot be longer than 10 characters")
    private String productCode;
    
    @NotBlank(message = "Product Name is required")
    @Size(max =50, message = "Product Name cannot be longer than 50 characters")
    private String productName;
    
    @Size(max =100, message = "Description cannot be longer than 100 characters")
    private String description;
    
    @NotNull(message = "Base Premium cannot be null")
    @Positive(message = "Base Premium must greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Base premium must be precision 10, scale 2")
    private BigDecimal basePremium;

    //constructor
    public CreateProductRequest(String productCode, String productName, String description, BigDecimal basePremium){
        this.productCode = productCode;
        this.productName = productName;
        this.description = description;
        this.basePremium = basePremium;
        //No active, default value is true in constructor
    }
    
    //JPA constructor
    protected CreateProductRequest(){
    }

    //setters
    public void setProductCode(String productCode){
        //tags do the check on @Valid
        this.productCode = productCode; 
    }
    
    public void setProductName(String productName){
        //tags do the check on @Valid
        this.productName = productName; 
    }
    
    public void setDescription(String description){
        this.description = description; 
    }
    
    public void setBasePremium(BigDecimal basePremium){
        //tags do the check on @Valid
        this.basePremium = basePremium; 
    }
    
    //getters
    
    public String getProductCode(){
        return productCode; 
    }
    
    public String getProductName(){
        return productName; 
    }
    
    public String getDescription(){
        return description; 
    }
    
    public BigDecimal getBasePremium(){
        return basePremium; 
    }

}
