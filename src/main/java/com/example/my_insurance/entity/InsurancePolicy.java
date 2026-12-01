package com.example.my_insurance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name="insurance_policy")
public class InsurancePolicy {
    
    public enum PolicyStatus{
    PENDING,
    ACTIVE,
    CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="policy_id")
    private Long policyId;
    
    @Column(name="policy_number", nullable=false, unique=true, length = 40)
    private String policyNumber;
    
    @Column(name="description", length = 100)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable=false, length = 10)
    private PolicyStatus status;
    
    @Column(name="monthly_premium", nullable=false, precision = 10, scale = 2)
    private BigDecimal monthlyPremium;
    
    @Column(name="start_date", nullable=false)
    private LocalDate startDate;
    
    @Column(name="end_date", nullable=false)
    private LocalDate endDate;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="client_id", nullable=false)
    private Client client;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="product_id", nullable=false)
    private Product product;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="vehicle_id", nullable=false)
    private Vehicle vehicle;

    //constructor
    public InsurancePolicy(String policyNumber, String description, PolicyStatus status, 
                           BigDecimal monthlyPremium, LocalDate startDate, LocalDate endDate, 
                           Client client, Product product, Vehicle vehicle){
        this.policyNumber = policyNumber;
        this.description = description;
        this.status = status;
        this.monthlyPremium = monthlyPremium;
        this.startDate = startDate;
        this.endDate = endDate;
        this.client = client;
        this.product = product;
        this.vehicle = vehicle;
    }

    //JPA constructor
    protected InsurancePolicy(){
    }
    
    //setters
  
    public void setPolicyId(Long policyId){
        if(policyId==null){
            throw new IllegalArgumentException("policyId cannot be null");
        }
        this.policyId = policyId; 
    }
    
    public void setPolicyNumber(String policyNumber){
        if(policyNumber==null){
            throw new IllegalArgumentException("policyNumber cannot be null");
        }
        this.policyNumber = policyNumber; 
    }
    
    public void setDescription(String description){
        this.description = description; 
    }
    
    public void setStatus(PolicyStatus status){
        if(status==null){
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }
    
    public void setMonthlyPremium(BigDecimal monthlyPremium){
        if(monthlyPremium ==null || monthlyPremium.compareTo(BigDecimal.ZERO) <=0){
            throw new IllegalArgumentException("Monthly Premium must be greater than 0");
        }
        this.monthlyPremium = monthlyPremium; 
    }

    public void setStartDate(LocalDate startDate){
        //check if the new start date violates the rule
        if(startDate==null || (endDate != null && endDate.compareTo(startDate) <= 0)){
            throw new IllegalArgumentException("Start date cannot be null");
        }
        this.startDate = startDate;
    }
    
    public void setEndDate(LocalDate endDate){
        if(startDate==null || endDate==null || endDate.compareTo(startDate) <= 0){
            throw new IllegalArgumentException("End date must be after the Start date " + startDate);
        }
        this.endDate = endDate;
    }
        
    public void setClient(Client client){
        if(client==null){
            throw new IllegalArgumentException("Client cannot be null");
        }
        this.client = client;
    }
    
    public void setProduct(Product product){
        if(product==null){
            throw new IllegalArgumentException("Product cannot be null");
        }
        this.product = product;
    }
        
    public void setVehicle(Vehicle vehicle){
        if(vehicle==null){
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        this.vehicle = vehicle;
    }
        
    //getters
    public Long getPolicyId(){
        return policyId; 
    }
    
    public String getPolicyNumber(){
        return policyNumber; 
    }
    
    public String getDescription(){
        return description; 
    }
    
    public PolicyStatus getStatus(){
        return status; 
    }
    
    public BigDecimal getMonthlyPremium(){
        return monthlyPremium; 
    }
    
    public LocalDate getStartDate(){
        return startDate; 
    }
    
    public LocalDate getEndDate(){
        return endDate; 
    }
    
    public Client getClient(){
        return client; 
    }
    
    public Product getProduct(){
        return product; 
    }
    
    public Vehicle getVehicle(){
        return vehicle; 
    }
    
    //object tostring
    @Override
    public String toString() {
        return "InsurancePolicy => {" +
                "id='" + policyId + '\'' +
                ", policyNumber='" + policyNumber + '\'' +
                ", status='" + status + '\'' +
                ", monthlyPremium='" + monthlyPremium + '\'' +  
                ", startDate='" + startDate + '\'' + 
                ", endDate='" + endDate + '\'' + 
                ", description='" + description + '\'' + '\n'+
                ", " + client + '\'' + '\n'+     
                ", " + product + '\'' + '\n'+
                ", " + vehicle + '\'' +                 
                "}"
                ;
    }
    
    //equals and hashcode
    
    //methods
}

