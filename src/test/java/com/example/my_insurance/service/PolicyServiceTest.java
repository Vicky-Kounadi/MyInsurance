package com.example.my_insurance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import com.example.my_insurance.dto.request.CreatePolicyRequest;
import com.example.my_insurance.dto.response.PolicyResponse;
import com.example.my_insurance.entity.Client;
import com.example.my_insurance.entity.InsurancePolicy;
import com.example.my_insurance.entity.InsurancePolicy.PolicyStatus;
import com.example.my_insurance.entity.Product;
import com.example.my_insurance.entity.Vehicle;
import com.example.my_insurance.exception.BusinessRuleException;
import com.example.my_insurance.exception.SearchNotFoundException;
import com.example.my_insurance.repository.ClientRepository;
import com.example.my_insurance.repository.InsurancePolicyRepository;
import com.example.my_insurance.repository.ProductRepository;
import com.example.my_insurance.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
public class PolicyServiceTest{
    
    @InjectMocks
    private PolicyService srv;
    
    //MOCK DEPEDENCIES
    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private InsurancePolicyRepository policyRepository;

    @Mock
    private PremiumCalculationService pcs;

    //TEST ENTITIES
    private Client createClient(){
        return new Client("Doe", "John", "123456789", "jd@gmail.com", "6911111111");
    }
    
    private Product createProduct(){
        return new Product("P-001", "TestProduct", null, new BigDecimal("100.0"));
    }

    private Vehicle createVehicle(Client client){
        return new Vehicle("ABC1234", "VEH00000000000004", "Fiat", "500", 2026, client);
    }
    
    private CreatePolicyRequest createPolicyRequest(Long clientId, Long vehicleId, Long productId){
        return new CreatePolicyRequest(null, LocalDate.of(2026, 12, 31), 
                        LocalDate.of(2027, 12, 31), clientId, vehicleId, productId);
    }


    //A VALID POLICY IS SAVED SUCCESFULLY
    @Test
    void shouldCreatePolicySuccess(){

        //i create test objects
        Client c = createClient();
        c.setClientId(1L);
        
        Product p = createProduct();
        p.setProductId(1L);
        
        Vehicle v = createVehicle(c);
        v.setVehicleId(1L);
        
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell mocks what to return
        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        when(pcs.calculateMonthlyPremium(p, v, req.getStartDate()))
                .thenReturn(new BigDecimal("105.00"));

        /*InsurancePolicy policy = new InsurancePolicy("IP-12345", null, PolicyStatus.PENDING, 
                                                        new BigDecimal("105.00"), req.getStartDate,
                                                        req.getEndDate, c, p, v);
        when(policyRepository.save(any(InsurancePolicy.class))).thenReturn(policy); */
            
        //i use the dynamic saved policy object to make the PolicyResponse
        //https://turgaykivrak.wordpress.com/2009/03/04/return-dynamic-result-from-mock-with-mockito/
        when(policyRepository.save(any(InsurancePolicy.class))).thenAnswer(
            new Answer<InsurancePolicy>() {
                @Override
                public InsurancePolicy answer(InvocationOnMock invocation) {
                    return invocation.getArgument(0);
                }
            }
        );

        //i call the method to test
        PolicyResponse response = srv.createPolicy(req);

        //i check the response
        assertNotNull(response);
        assertNotNull(response.getPolicyNumber());
        assertTrue(response.getPolicyNumber().startsWith("IP-"));
        assertEquals(new BigDecimal("105.00"), response.getMonthlyPremium());
        assertEquals(PolicyStatus.PENDING, response.getStatus());

        //i check if mocks where called
        verify(policyRepository, times(1))
                .save(any(InsurancePolicy.class));

        verify(pcs, times(1))
                .calculateMonthlyPremium(p, v, req.getStartDate());
    }

    //NULL REQUEST
    @Test
    void shouldThrowBusExceptionRequestIsNull(){
        
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(null)
        );
        
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    //INVALID DATES
    @Test
    void shouldThrowBusExceptionInvalidDates(){
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //null start date
        req.setStartDate(null);
        req.setEndDate(LocalDate.of(2027, 12, 31));
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
        
        //null end date
        req.setStartDate(LocalDate.of(2026, 12, 31));
        req.setEndDate(null);
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
        
        //start date before today
        req.setStartDate(LocalDate.of(2024, 12, 31));
        req.setEndDate(LocalDate.of(2027, 12, 31));
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
        
        //end date before start date
        req.setStartDate(LocalDate.of(2026, 12, 31));
        req.setEndDate(LocalDate.of(2020, 12, 31));
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
        
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }

    //CLIENT DOESNT EXIST
    @Test
    void shouldThrowSearchExceptionClientNotExist(){
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell the mock that it should know that client 1 doesnt exist
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(
            SearchNotFoundException.class,
            () -> srv.createPolicy(req)
        );
        
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    //VEHICLE DOESNT EXIST
    @Test
    void shouldThrowSearchExceptionVehicleNotExist(){
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell the mock that it should know that client 1 doesnt exist
        when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(
            SearchNotFoundException.class,
            () -> srv.createPolicy(req)
        );
        
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    //PRODUCT DOESNT EXIST
    @Test
    void shouldThrowSearchExceptionProductNotExist(){
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell the mock that it should know that client 1 doesnt exist
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(
            SearchNotFoundException.class,
            () -> srv.createPolicy(req)
        );
        
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    //INACTIVE PRODUCT
    @Test
    void shouldThrowBusExceptionInactiveProduct(){
        //i create test objects
        Client c = createClient();
        c.setClientId(1L);
        
        Vehicle v = createVehicle(c);
        v.setVehicleId(1L);
        
        Product p = createProduct();
        p.setProductId(1L);
        p.setActive(false);
        
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell mocks what to return
        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
    
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }

    //VEHICLE BELONGS TO ANOTHER CLIENT
    @Test
    void shouldThrowBusExceptionVehicleBelongsAnotherClient(){
        //i create test objects
        Client c1 = createClient();
        c1.setClientId(1L);
        
        Client c2 = createClient();
        c2.setClientId(2L);
        
        Vehicle v = createVehicle(c1);
        v.setVehicleId(1L);
        
        Product p = createProduct();
        p.setProductId(1L);
        
        CreatePolicyRequest req = createPolicyRequest(2L, 1L, 1L);

        //i tell mocks what to return
        when(clientRepository.findById(2L)).thenReturn(Optional.of(c2));
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        
        assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );
    
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    
    //MONTHLY PREMIUM CALCULATION FAILS / PROPAGATES EXCEPTION
    @Test
    void shouldPremiumCalculationFails(){

        //i create test objects
        Client c = createClient();
        c.setClientId(1L);
        
        Product p = createProduct();
        p.setProductId(1L);
        
        Vehicle v = createVehicle(c);
        v.setVehicleId(1L);
        
        CreatePolicyRequest req = createPolicyRequest(1L, 1L, 1L);

        //i tell mocks what to return
        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        
        //i make premium calculation service throw an exception
        when(pcs.calculateMonthlyPremium(p, v, req.getStartDate()))
                .thenThrow(new BusinessRuleException("Premium calculation failed"));

        //i keep the exception thrown that is propagated
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> srv.createPolicy(req)
        );

        //i check if its the correct exception
        assertEquals("Premium calculation failed", exception.getMessage());
    
        //no save was done / rollback
        verify(policyRepository, never()).save(any(InsurancePolicy.class));
    }
    
    
    
}
