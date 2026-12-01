package com.example.my_insurance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.example.my_insurance.entity.Product;
import com.example.my_insurance.entity.Vehicle;
import com.example.my_insurance.exception.BusinessRuleException;

public class PremiumCalculationServiceTest{
    private final PremiumCalculationService srv = new PremiumCalculationService();

    private final LocalDate startDate = LocalDate.of(2026, 1, 1);

    private Product createProduct(String basePremium){
        return new Product("P-001", "TestProduct", null,
                        basePremium == null? null : new BigDecimal(basePremium));
                        //must allow it to pass null for the test
    }

    private Vehicle createVehicle(int manufacturingYear){
        return new Vehicle("ΑΒΓ1234", "VEH00000000000004", 
                        "Fiat", "500", manufacturingYear, null);
    }
    
    //IF BASE PREMIUM IS <=0 OR NULL
    @Test
    void shouldThrowBusExceptionInvalidBasePremium(){

        //zero base premium
        assertThrows(
                BusinessRuleException.class,
                () -> srv.calculateMonthlyPremium(
                        createProduct("0.00"),
                        createVehicle(2026),startDate)
        );
        
        //negative base premium
        assertThrows(
                BusinessRuleException.class,
                () -> srv.calculateMonthlyPremium(
                        createProduct("-1.00"),
                        createVehicle(2026),startDate)
        );
        
        //null base premium
        assertThrows(
                BusinessRuleException.class,
                () -> srv.calculateMonthlyPremium(
                        createProduct(null),
                        createVehicle(2026),startDate)
        );
    }
    
    //IF MANUFACTURE YEAR AFTER START DATE / NEGATIVE AGE
    @Test
    void shouldThrowBusExceptionManufYearAfterStartDate(){

        assertThrows(
                BusinessRuleException.class,
                () -> srv.calculateMonthlyPremium(
                        createProduct("100.00"),
                        createVehicle(2028),startDate)
        );
    }
    
    //IF IT ACTUALLY CALCULATES CORRECTLY
    @Test
    void shouldCalculatePremiumForEachVehicleAgeSpan(){
        
        //age=0, perc 0.05
        assertEquals(
                new BigDecimal("105.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2026), startDate)
        );
        
        //age=3, perc 0.05
        assertEquals(
                new BigDecimal("105.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2023), startDate)
        );
        
        //age=4, perc 0.1
        assertEquals(
                new BigDecimal("110.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2022), startDate)
        );
        
        //age=7, perc 0.1
        assertEquals(
                new BigDecimal("110.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2019), startDate)
        );
        
        //age=8, perc 0.2
        assertEquals(
                new BigDecimal("120.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2018), startDate)
        );
        
        //age=12, perc 0.2
        assertEquals(
                new BigDecimal("120.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2014), startDate)
        );

        //age=13, perc 0.3
        assertEquals(
                new BigDecimal("130.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"),
                    createVehicle(2013), startDate)
        );
        
        //age=16, perc 0.3
        assertEquals(
                new BigDecimal("130.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"),
                    createVehicle(2010), startDate)
        );

        //age=17, perc 0.4
        assertEquals(
                new BigDecimal("140.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2008), startDate)
        );
        
        //age=20, perc 0.4
        assertEquals(
                new BigDecimal("140.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2006), startDate)
        );

        //age=21, perc 0.5
        assertEquals(
                new BigDecimal("150.00"),
                srv.calculateMonthlyPremium(
                    createProduct("100.00"), 
                    createVehicle(2005), startDate)
        );
    }
    
    //FINAL PREMIUM IS CORRECT FORMAT / ROUNDS CORRECTLY
    @Test
    void shouldRoundFinalPremiumCorrectly(){
        
        //age=0, perc=0.05, extra= 5.025, res= 105.525
        BigDecimal res= srv.calculateMonthlyPremium(
                            createProduct("100.50"), 
                            createVehicle(2026), startDate);
                            
        assertEquals(new BigDecimal("105.53"), res);
    }
    
    
}
