package com.example.my_insurance.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.my_insurance.service.PolicyService;
import com.example.my_insurance.dto.request.UpdatePolicyStatusRequest;
import com.example.my_insurance.dto.request.CreatePolicyRequest;
import com.example.my_insurance.dto.response.ClientResponse;
import com.example.my_insurance.dto.response.PolicyResponse;
import com.example.my_insurance.entity.InsurancePolicy.PolicyStatus;
import com.example.my_insurance.exception.SearchNotFoundException;

import tools.jackson.databind.ObjectMapper;


@WebMvcTest(PolicyController.class)
public class PolicyControllerTest {

    //simulates an HTTP request to controller
    @Autowired
    private MockMvc mockMvc;
    
    //converts Java request DTO into JSON - Serialize
    @Autowired
    private ObjectMapper objectMapper;

    //replaces the real PolicyService with a mock
    @MockitoBean
    private PolicyService srv;

    
    //CREATE POLICY SUCCESS 201
    @Test
    void shouldCreatePolicySuccess() throws Exception {

        CreatePolicyRequest req = new CreatePolicyRequest("Test policy",
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    1L,1L,1L
        );

        PolicyResponse expectedResp = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.PENDING, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    null, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        when(srv.createPolicy(any(CreatePolicyRequest.class))).thenReturn(expectedResp);
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(post("/api/policies")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)));
          
        response.andDo(print());  
        response.andExpect(status().isCreated());
        response.andExpect(jsonPath("policyNumber").value("IP-12345"));
        response.andExpect(jsonPath("status").value("PENDING"));

        //i check thatservice waas called
        verify(srv, times(1)).createPolicy(any(CreatePolicyRequest.class));

    }
    
    //NOT CREATE POLICY INVALID REQUEST 400
    @Test
    void shouldReturn400CreatePolicyRequestIsInvalid() throws Exception {

        //startDate should be valid
        CreatePolicyRequest req = new CreatePolicyRequest("Test policy",
                    null, 
                    LocalDate.of(2027, 12, 10),
                    1L,1L,1L
        );

        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(post("/api/policies")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)));
          
        response.andDo(print());  
        response.andExpect(status().isBadRequest());
        
        //i check that service was never called
        verify(srv, never()).createPolicy(any(CreatePolicyRequest.class));

    }

    //NOT CREATE POLICY TYPO IN REQUEST 400
    @Test
    void shouldReturn400WhenCreatePolicyTypoRequest() throws Exception {

        //i send HTTP request and check response
        //https://www.mentornxt.com/learn/java/testing-and-code-quality/testing-spring-applications/spring-controller-validation-tests
        ResultActions response= mockMvc.perform(post("/api/policies")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString("""
                                                        {
                                                            "description": "Test policy",
                                                            "startDate": "not",
                                                            "endDate": "2027-12-10",
                                                            "clientId": 1,
                                                            "vehicleId": 1,
                                                            "productId": 1
                                                        }
            """)));
          
        response.andDo(print());  
        response.andExpect(status().isBadRequest());
        
        //i check that service was never called
        verify(srv, never()).createPolicy(any(CreatePolicyRequest.class));
    }

    /************************************************************************************/

    //GET POLICY BY NUMBER SUCCESS 200 
    @Test
    void shouldGetPolicyByNumberSuccessfully() throws Exception {

        PolicyResponse expectedResp = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.PENDING, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    null, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        when(srv.getPolicyByNumber("IP-12345")).thenReturn(expectedResp);
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies/IP-12345"));

        response.andDo(print());  
        response.andExpect(status().isOk());
        response.andExpect(jsonPath("policyNumber").value("IP-12345"));
        response.andExpect(jsonPath("status").value("PENDING"));
        
        //i check thatservice waas called
        verify(srv, times(1)).getPolicyByNumber("IP-12345");

    }

    //GET POLICY BY NUMBER FAILURE 404
    @Test
    void shouldReturn404WhenPolicyNumberNotFound() throws Exception {
        
        //i tell the mock what to return for this req
        when(srv.getPolicyByNumber("IP-12345")).thenThrow(new SearchNotFoundException("Policy not found"));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies/IP-12345"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).getPolicyByNumber("IP-12345");

    }
    
    /************************************************************************************/

    //GET ALL POLICIES SUCCESS 200 
    @Test
    void shouldGetAllPoliciesSuccessfully() throws Exception {

        PolicyResponse expectedResp1 = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.PENDING, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    null, null,null
        );
        PolicyResponse expectedResp2 = new PolicyResponse(
                    1L, "IP-98765", "Test policy2",
                    PolicyStatus.ACTIVE, new BigDecimal("200.00"),
                    LocalDate.of(2027, 12, 10),
                    LocalDate.of(2028, 12, 10),
                    null, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        when(srv.getAllPolicies()).thenReturn(List.of(expectedResp1, expectedResp2));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies"));

        response.andDo(print());  
        response.andExpect(status().isOk());
        
        //i check that the response contains 2 policies
        response.andExpect(jsonPath("length()").value(2));
        //i check that the policies are correct
        response.andExpect(jsonPath("[0].policyNumber").value("IP-12345"));
        response.andExpect(jsonPath("[1].policyNumber").value("IP-98765"));
        
        //i check thatservice waas called
        verify(srv, times(1)).getAllPolicies();

    }

    //GET ALL POLICIES FAILURE 404
    @Test
    void shouldReturn404WhenNoPoliciesExist() throws Exception {
        
        //i tell the mock what to return for this req
        when(srv.getAllPolicies()).thenThrow(new SearchNotFoundException("No Policies found"));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).getAllPolicies();

    }
    
    /************************************************************************************/

    //GET POLICIES BY clientId SUCCESS 200 
    @Test
    void shouldGetPoliciesByClientSuccessfully() throws Exception {

        ClientResponse cr = new ClientResponse(1L, "John", "Doe", "123456789", "jd@gmail.com", "6912345678");

        PolicyResponse expectedResp = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.PENDING, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    cr, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        when(srv.getPoliciesByClient(1L)).thenReturn(List.of(expectedResp));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/clients/1/policies"));

        response.andDo(print());  
        response.andExpect(status().isOk());
    
        //i check that the policies are correct
        response.andExpect(jsonPath("length()").value(1));
        response.andExpect(jsonPath("[0].policyNumber").value("IP-12345"));

        //i check thatservice waas called
        verify(srv, times(1)).getPoliciesByClient(1L);

    }

    //GET POLICY BY clientId DOES NOT EXIST FAILURE 404
    @Test
    void shouldReturn404WhenClientDoesNotExist() throws Exception {
        
        //i tell the mock what to return for this req
        when(srv.getPoliciesByClient(1L)).thenThrow(new SearchNotFoundException("Client not found"));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/clients/1/policies"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).getPoliciesByClient(1L);

    }
    
    //GET POLICY BY clientId HAS NO POLICIES FAILURE 404
    @Test
    void shouldReturn404WhenClientHasNoPolicies() throws Exception {
        
        //i tell the mock what to return for this req
        when(srv.getPoliciesByClient(1L)).thenThrow(new SearchNotFoundException("No Policies found"));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/clients/1/policies"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).getPoliciesByClient(1L);

    }
    
    /************************************************************************************/

    //GET POLICY STATUS SUCCESS 200 
    @Test
    void shouldGetPolicyStatusSuccessfully() throws Exception {

        PolicyResponse expectedResp = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.PENDING, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    null, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        when(srv.getPolicyStatus("IP-12345")).thenReturn(expectedResp.getStatus());
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies/IP-12345/status"));

        response.andDo(print());  
        response.andExpect(status().isOk());
    
        //i check that the policies are correct
        response.andExpect(content().string("\"PENDING\""));
        
        //i check thatservice waas called
        verify(srv, times(1)).getPolicyStatus("IP-12345");

    }

    //GET POLICY STATUS POLICY NOT FOUND FAILURE 404
    @Test
    void shouldReturn404WhenPolicyNotFound() throws Exception {
        
        //i tell the mock what to return for this req
        when(srv.getPolicyStatus("IP-12345")).thenThrow(new SearchNotFoundException("No Policies found"));
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(get("/api/policies/IP-12345/status"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).getPolicyStatus("IP-12345");

    }
    
    /************************************************************************************/

    //UPDATE POLICY SUCCESS 200
    @Test
    void shouldUpdatePolicyStatusSuccess() throws Exception {

        UpdatePolicyStatusRequest req = new UpdatePolicyStatusRequest(PolicyStatus.ACTIVE);

        PolicyResponse expectedResp = new PolicyResponse(
                    1L, "IP-12345", "Test policy",
                    PolicyStatus.ACTIVE, new BigDecimal("105.00"),
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2027, 12, 10),
                    null, null,null
        );
        
        //i tell the mock what to return for this req
        //NOTE-TO-SELF: The request received by the controller is deserialized from JSON into a 
        //new CreatePolicyRequest object
        //when(srv.createPolicy(req)).thenReturn(expectedResp);
        
        //needs eq for path
        //https://kodejava.org/how-do-i-verify-method-calls-with-mockito-and-junit/
        when(srv.updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class))).thenReturn(expectedResp);
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(patch("/api/policies/IP-12345/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)));
          
        response.andDo(print());  
        response.andExpect(status().isOk());
        response.andExpect(jsonPath("policyNumber").value("IP-12345"));
        response.andExpect(jsonPath("status").value("ACTIVE"));

        //i check thatservice waas called
        verify(srv, times(1)).updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class));

    }
    
    //UPDATE POLICY INVALID STATUS FAILURE 400
    @Test
    void shouldReturn400WhenUpdateStatusRequestInvalid() throws Exception {

        UpdatePolicyStatusRequest req = new UpdatePolicyStatusRequest(null);

        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(patch("/api/policies/IP-12345/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)));
          
        response.andDo(print());  
        response.andExpect(status().isBadRequest());
        
        //i check that service was never called
        verify(srv, never()).updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class));

    }
    
    //UPDATE POLICY NO POLICY FOUND FAILURE 400
    @Test
    void shouldReturn404WhenUpdatingPolicyNotExist() throws Exception {

        UpdatePolicyStatusRequest req = new UpdatePolicyStatusRequest(PolicyStatus.ACTIVE);

        //i tell the mock what to return for this req
        when(srv.updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class))).thenThrow(new SearchNotFoundException("Policy not found"));

        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(patch("/api/policies/IP-12345/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)));
          
        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class));

    }
    
    //NOT UPDATE POLICY TYPO IN REQUEST 400
    @Test
    void shouldReturn400WhenUpdateStatusTypoRequest() throws Exception {

        //i send HTTP request and check response
        //https://www.mentornxt.com/learn/java/testing-and-code-quality/testing-spring-applications/spring-controller-validation-tests
        ResultActions response= mockMvc.perform(patch("/api/policies/IP-12345/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString("""
                                                        {
                                                            "status": "ACTIV-A",
                                                        }
            """)));
          
        response.andDo(print());  
        response.andExpect(status().isBadRequest());
        
        //i check that service was never called
        verify(srv, never()).updatePolicyStatus(eq("IP-12345"), any(UpdatePolicyStatusRequest.class));
    }
    
    /************************************************************************************/

    //DELETE POLICY SUCCESS 200 
    @Test
    void shouldDeletePolicySuccessfully() throws Exception {
 
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(delete("/api/policies/IP-12345"));

        response.andDo(print());  
        response.andExpect(status().isOk());
    
        //i check that the policies are correct
        response.andExpect(content().string("Policy deleted successfully"));
        
        //i check thatservice waas called
        verify(srv, times(1)).deletePolicy("IP-12345");

    }

    //DELETE POLICY POLICY NOT FOUND FAILURE 404
    @Test
    void shouldReturn404WhenDeletePolicyNotFound() throws Exception {
        
        //i tell the mock what to return for this req
        //when(srv.deletePolicy("IP-12345")).thenThrow(new SearchNotFoundException("No Policies found"));
        doThrow(new SearchNotFoundException("No Policies found")).when(srv).deletePolicy("IP-12345");
        
        //i send HTTP request and check response
        ResultActions response= mockMvc.perform(delete("/api/policies/IP-12345"));

        response.andDo(print());  
        response.andExpect(status().isNotFound());
        
        //i check that service was called
        verify(srv, times(1)).deletePolicy("IP-12345");

    }
    
    
}
