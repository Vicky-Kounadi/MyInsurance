package com.example.my_insurance.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.my_insurance.dto.request.UpdatePolicyStatusRequest;
import com.example.my_insurance.dto.request.CreatePolicyRequest;

import com.example.my_insurance.dto.response.ClientResponse;
import com.example.my_insurance.dto.response.PolicyResponse;
import com.example.my_insurance.dto.response.ProductResponse;
import com.example.my_insurance.dto.response.VehicleResponse;

import com.example.my_insurance.exception.BusinessRuleException;
import com.example.my_insurance.exception.SearchNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.my_insurance.entity.Client;
import com.example.my_insurance.entity.InsurancePolicy;
import com.example.my_insurance.entity.InsurancePolicy.PolicyStatus;
import com.example.my_insurance.entity.Product;
import com.example.my_insurance.entity.Vehicle;

import com.example.my_insurance.repository.ClientRepository;
import com.example.my_insurance.repository.InsurancePolicyRepository;
import com.example.my_insurance.repository.ProductRepository;
import com.example.my_insurance.repository.VehicleRepository;

@Service
public class PolicyService {
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final VehicleRepository vehicleRepository;
    private final InsurancePolicyRepository policyRepository;
    private final PremiumCalculationService pcs;
    
    //constructor
    public PolicyService(ClientRepository clientRepository, ProductRepository productRepository,
                        VehicleRepository vehicleRepository,InsurancePolicyRepository policyRepository,
                        PremiumCalculationService pcs){
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.vehicleRepository = vehicleRepository;
        this.policyRepository = policyRepository;
        this.pcs = pcs;
    }
    
    public PolicyResponse makePolicyResponse(InsurancePolicy policy){
        //make the response
        ClientResponse cResponse= new ClientResponse(
            policy.getClient().getClientId(),
            policy.getClient().getFirstName(),
            policy.getClient().getLastName(),
            policy.getClient().getVat(),
            policy.getClient().getEmail(),
            policy.getClient().getPhone()
        );
        
        VehicleResponse vResponse= new VehicleResponse(
            policy.getVehicle().getVehicleId(),
            policy.getVehicle().getRegistrationNumber(),
            policy.getVehicle().getManufacturer(),
            policy.getVehicle().getModel()
        );
        
        ProductResponse pResponse= new ProductResponse(
            policy.getProduct().getProductId(),
            policy.getProduct().getProductCode(),
            policy.getProduct().getProductName()
        );
        
        return new PolicyResponse(
            policy.getPolicyId(),
            policy.getPolicyNumber(),
            policy.getDescription(),
            policy.getStatus(),
            policy.getMonthlyPremium(),
            policy.getStartDate(),
            policy.getEndDate(),
            cResponse,
            vResponse,
            pResponse
        );
    }
    
    //CREATE A NEW POLICY
    @Transactional
    public PolicyResponse createPolicy(CreatePolicyRequest request){
        
        //validate request correctness first and then check the DB
        if (request == null) {
            throw new BusinessRuleException("Request cannot contain null");
        }

        //year validity was never checked, cause i dont use setters
        if (request.getStartDate() == null || request.getEndDate() == null ||
            request.getStartDate().compareTo(LocalDate.now()) <0 ||
            request.getEndDate().compareTo(request.getStartDate()) <= 0) {
            throw new BusinessRuleException("Invalid dates");
        }

        //find client, vehicle, product in theor reps
        Client c = clientRepository.findById(request.getClientId()).orElse(null);
        Product p = productRepository.findById(request.getProductId()).orElse(null);
        Vehicle v = vehicleRepository.findById(request.getVehicleId()).orElse(null);
    
        //if client n product requested DONT exist in the DB throw exception
        if(c == null){
            throw new SearchNotFoundException("Client "+ request.getClientId() + " does not exist"); //404
        }
        if(p == null){
            throw new SearchNotFoundException("Product "+ request.getProductId() + " does not exist"); //404
        }
        if(v == null){
            throw new SearchNotFoundException("Vehicle "+ request.getVehicleId() + " does not exist"); //404
        }
        
        //if product requested IS NOT active throw exception
        if(!p.isActive()){
            throw new BusinessRuleException("Product "+ request.getProductId() + " is not active"); //400
        }
        
        //if client doesnt own vehicle throw exception
        if( !v.getClient().getClientId().equals(c.getClientId()) ) {
            throw new BusinessRuleException("Client "+ request.getClientId() + " does not own Vehicle "+ request.getVehicleId()); //400
        }
        
        //if overlapping dates with existing non-cancelled policy for same vehicle, same product
        List<InsurancePolicy> overlappingPol =
        policyRepository.findByVehicle_VehicleIdAndProduct_ProductIdAndStatusNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                v.getVehicleId(), p.getProductId(), PolicyStatus.CANCELLED,
                request.getEndDate(), request.getStartDate()
        );
        if ( !overlappingPol.isEmpty() ){
            throw new BusinessRuleException("This vehicle already has a policy for this product during the requested date span");//404
        }
        
        //MAKE the new policy with the request fields
        BigDecimal calculatedMonthlyPremium = pcs.calculateMonthlyPremium(p, v, request.getStartDate());
        
        InsurancePolicy policy= new InsurancePolicy(generatePolicyNumber(), 
            request.getDescription(), PolicyStatus.PENDING, calculatedMonthlyPremium,
                request.getStartDate(),request.getEndDate(),
                    c,p,v);
 
        //SAVE the new policy in the DB and store it
        InsurancePolicy saved = policyRepository.save(policy);

        return makePolicyResponse(saved);
           
    }
    
    //NOTE-TO-SELF: I changed lenght from 20 to 40, cause uuid produces longer than expected
    //https://www.w3schools.com/tools/tool_uuid.php
    private String generatePolicyNumber(){
        return "IP-"+ java.util.UUID.randomUUID();
    }
    
    //GET POLICY BY NUMBER
    public PolicyResponse getPolicyByNumber(String policyNumber) {
        
        //use the find with Entity Graph cause i need the joined attrobutes for makePolicyResponse
        List<InsurancePolicy> ps = policyRepository.findWithAttributesByPolicyNumber(policyNumber);
        //List<InsurancePolicy> ps = policyRepository.findByPolicyNumber(policyNumber);
        
        //no policies
        if (ps.isEmpty()) {
            throw new SearchNotFoundException("Policy " +policyNumber+ " not found");//404
        }
        
        return makePolicyResponse(ps.get(0));
    }
    
    //GET ALL POLICIES
    public List<PolicyResponse> getAllPolicies() {
        
        //use the find with Entity Graph cause i need the joined attrobutes for makePolicyResponse
        List<InsurancePolicy> policies = policyRepository.findAllWithAttributes();
        //List<InsurancePolicy> policies = policyRepository.findAll();
        
        //no policies
        if (policies.isEmpty()) {
            throw new SearchNotFoundException("No policies found");//404
        }
        
        List<PolicyResponse> allPolicies = new ArrayList<>();

        for (InsurancePolicy ps : policies) {
            PolicyResponse pResponse = makePolicyResponse(ps);
            allPolicies.add(pResponse);
        }
        return allPolicies;
    }

    //GET POLICIES BY CLIENT
    public List<PolicyResponse> getPoliciesByClient(Long clientId) {
        //check if client exists
        if (!clientRepository.existsById(clientId)) {
            throw new SearchNotFoundException("Client " +clientId +" not found");//404
        }
    
        //use the find with Entity Graph cause i need the joined attrobutes for makePolicyResponse
        List<InsurancePolicy> policies = policyRepository.findWithAttributesByClient_clientId(clientId);
        //List<InsurancePolicy> policies = policyRepository.findByClient_clientId(clientId);
        
        //no policies
        if (policies.isEmpty()) {
            throw new SearchNotFoundException("Client has no policies");//404
        }
        
        List<PolicyResponse> allPolicies = new ArrayList<>();

        for (InsurancePolicy ps : policies) {
            PolicyResponse pResponse = makePolicyResponse(ps);
            allPolicies.add(pResponse);
        }
        return allPolicies;
    }
    
    //GET POLICY STATUS
    public PolicyStatus getPolicyStatus(String policyNumber){
        List<InsurancePolicy> policies = policyRepository.findByPolicyNumber(policyNumber);
        //no policies
        if (policies.isEmpty()) {
            throw new SearchNotFoundException("Policy " +policyNumber+ " not found");//404
        }

        return policies.get(0).getStatus();
    }
    
    //UPDATE POLICY STATUS
    @Transactional 
    public PolicyResponse updatePolicyStatus(String policyNumber, UpdatePolicyStatusRequest request){
        //validate request correctness first and then check the DB
        if (request == null || request.getStatus() == null) {
            throw new BusinessRuleException("Request cannot contain null");//400
        }
        
        List<InsurancePolicy> ps = policyRepository.findByPolicyNumber(policyNumber);
        //no policies
        if (ps.isEmpty()) {
            throw new SearchNotFoundException("Policy " +policyNumber+ " not found");//404
        }
        
        InsurancePolicy myPolicy = ps.get(0);
        
        //validate status change
        if( !isValidStatusChange(myPolicy.getStatus(), request.getStatus())){
            throw new BusinessRuleException("Cannot change policy status from "+ myPolicy.getStatus() + "to " +request.getStatus());//400
        }
        
        myPolicy.setStatus(request.getStatus());
        policyRepository.save(myPolicy);
        
        return makePolicyResponse(myPolicy);
    }
    
    private boolean isValidStatusChange(PolicyStatus curStatus, PolicyStatus newStatus){
        //FORBIDEN: ACTIVE -> PENDING
        //          CANCELLED -> PENDING
        //          CANCELLED -> ACTIVE  -must cretae new one-
        
        if((curStatus==PolicyStatus.ACTIVE && newStatus==PolicyStatus.PENDING)
            || (curStatus==PolicyStatus.CANCELLED && newStatus==PolicyStatus.PENDING)
            || (curStatus==PolicyStatus.CANCELLED && newStatus==PolicyStatus.ACTIVE)){
                
            return false;
        }
        return true;  
    }
    
    //DELETE POLICY BY NUMBER
    @Transactional 
    public void deletePolicy(String policyNumber){
        List<InsurancePolicy> policies = policyRepository.findByPolicyNumber(policyNumber);
        //no policies
        if (policies.isEmpty()) {
            throw new SearchNotFoundException("Policy " +policyNumber+ " not found");//404
        }

        policyRepository.delete(policies.get(0));
    }
    
}
