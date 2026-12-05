package com.example.my_insurance.messaging.event;

//i want to separate the event DTO from my normal app and not get extra fields
public class PolicyCreatedEvent {
    private String eventId;
    private String policyNumber;
    private Long clientId;
    private Long vehicleId;
    private String productName;
    private boolean isError;
    
    //constructor
    public PolicyCreatedEvent(String eventId, String policyNumber, Long clientId,Long vehicleId,
                            String productName,boolean isError){
        this.eventId= eventId;
        this.policyNumber= policyNumber;
        this.clientId= clientId;
        this.vehicleId= vehicleId;
        this.productName= productName;
        this.isError= isError;
    }
    
    //JPA constructor
    public PolicyCreatedEvent(){
    }
    
    //setters
    public void setEventId(String eventId){
        if(eventId==null){
            throw new IllegalArgumentException("eventId cannot be null");
        }
        this.eventId=eventId;
    }
    
    public void setPolicyNumber(String policyNumber){
        if(policyNumber==null){
            throw new IllegalArgumentException("policyNumber cannot be null");
        }
        this.policyNumber = policyNumber; 
    }
    
    public void setClientId(Long clientId){
        if (clientId==null) {
            throw new IllegalArgumentException("clientId cannot be blank");
        }
        this.clientId = clientId; 
    }
    
    public void setVehicleId(Long vehicleId){
        if (vehicleId==null) {
            throw new IllegalArgumentException("vehicleId cannot be blank");
        }
        this.vehicleId = vehicleId; 
    }
    
    public void setProductName(String productName){
        if (productName==null || productName.isBlank()) {
            throw new IllegalArgumentException("Product Name cannot be blank");
        }
        this.productName = productName; 
    }
    
    public void setIsError(boolean isError){
        this.isError = isError; 
    }
    
    //getters
    public String getEventId(){
        return eventId;
    }  
      
    public String getPolicyNumber(){
        return policyNumber;
    }
    
    public Long getClientId(){
        return clientId;
    }
    
    public Long getVehicleId(){
        return vehicleId;
    }
    
    public String getProductName(){
        return productName;
    }
    
    public boolean getIsError(){
        return isError;
    }

}
