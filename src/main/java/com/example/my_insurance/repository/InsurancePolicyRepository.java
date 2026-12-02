package com.example.my_insurance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.my_insurance.entity.InsurancePolicy;
import com.example.my_insurance.entity.InsurancePolicy.PolicyStatus;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, Long> {
    /*findById(), findAll(), save(), deleteById() is inherited by JpaRepository*/
    List<InsurancePolicy> findByPolicyNumber(String policyNumber);
    List<InsurancePolicy> findByStatus(PolicyStatus status);
    
    List<InsurancePolicy> findByClient_clientId(Long clientId);
    List<InsurancePolicy> findByVehicle_vehicleId(Long VehicleId);
    
    //Extra methods to fix the makePolicyResponse N+1 Problem with Entity Graph
    @EntityGraph(attributePaths = {"client", "vehicle", "product"})
    List<InsurancePolicy> findWithAttributesByPolicyNumber(String policyNumber);
    
    @EntityGraph(attributePaths = {"client", "vehicle", "product"})
    List<InsurancePolicy> findWithAttributesByClient_clientId(Long clientId);
    
    //findAll didnt have anywhere to put the WithAttributes in the name to work, so i override what it does
    //https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
    @EntityGraph(attributePaths = {"client", "vehicle", "product"})
    @Query("SELECT policy FROM InsurancePolicy policy")
    List<InsurancePolicy> findAllWithAttributes();
}
