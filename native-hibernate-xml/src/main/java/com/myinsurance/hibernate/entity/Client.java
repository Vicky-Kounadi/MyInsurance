package com.myinsurance.hibernate.entity;

//import jakarta.persistence.*;

//same as spring but NO ANNOTATIONS/TAGS - HIBERNATE Client.hbm.xml does their job

//@Entity
//@Table(name="client")
public class Client {
    
    //@Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    //@Column(name="client_id")
    private Long clientId;
    
    //@Column(name = "vat", nullable = false, unique = true, length = 9)
    private String vat;
    
    //@Column(name="last_name", nullable=false, length = 50)
    private String lastName;
    
    //@Column(name="first_name", nullable=false, length = 50)
    private String firstName;
    
    //@Column(name="email", nullable=false, unique=true, length = 100)
    private String email;
    
    //@Column(name="phone", nullable=false, length = 20)
    private String phone;

    //constructor
    public Client(String lastName, String firstName, String vat, String email, String phone){
        this.lastName = lastName;
        this.firstName = firstName;
        this.vat = vat;
        this.email = email;
        this.phone = phone;
    }
    
    //JPA constructor
    protected Client() {
    }

    //setters
    public void setClientId(Long clientId){
        if (clientId==null) {
            throw new IllegalArgumentException("clientId cannot be blank");
        }
        this.clientId = clientId; 
    }
    
    public void setLastName(String lastName){
        if (lastName==null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name cannot be blank");
        }
        this.lastName = lastName; 
    }
    
    public void setFirstName(String firstName){
        if (firstName==null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name cannot be blank");
        }
        this.firstName = firstName;
    }
    
    public void setVat(String vat){
        if(vat==null || !vat.matches("\\d{9}")){
            throw new IllegalArgumentException("VAT must be in valid format");
        }
        this.vat = vat;
    }
    
    public void setEmail(String email){
        if(email==null || email.isBlank()){
            throw new IllegalArgumentException("Email cannot be blank");
        }
        this.email = email;
    }
    
    public void setPhone(String phone){
        if(phone==null || phone.isBlank()){
            throw new IllegalArgumentException("Phone cannot be blank");
        }
        this.phone = phone;
    }
        
    //getters
    public Long getClientId(){
        return clientId; 
    }
    
    public String getLastName(){
        return lastName; 
    }
    
    public String getFirstName(){
        return firstName; 
    }
    
    public String getVat(){
        return vat; 
    }
    
    public String getEmail(){
        return email; 
    }
    
    public String getPhone(){
        return phone; 
    }
    
    //object tostring
    @Override
    public String toString() {
        return "Client => {" +
                "id='" + clientId + '\'' +
                ", VAT='" + vat + '\'' +
                ", lastName='" + lastName + '\'' +
                ", firstName='" + firstName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +                    
                "}"
                ;
    }
    
    //equals and hashcode
    
    //methods
}


