package com.example.my_insurance.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.my_insurance.service.PolicyService;
import com.example.my_insurance.dto.request.CreatePolicyRequest;
import com.example.my_insurance.dto.response.PolicyResponse;
import com.example.my_insurance.entity.InsurancePolicy.PolicyStatus;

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
    void shouldCreatePolicySuccessfully() throws Exception {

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
    
    
}
