package com.example.my_insurance.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.example.my_insurance.entity.Product;
import com.example.my_insurance.entity.Vehicle;
import com.example.my_insurance.exception.BusinessRuleException;

@Service
public class PremiumCalculationService {
    
    public PremiumCalculationService(){
    }
    
    public BigDecimal calculateMonthlyPremium(Product p, Vehicle v, LocalDate startDate){
        if(p.getBasePremium()== null || p.getBasePremium().compareTo(BigDecimal.ZERO) <=0){
            throw new BusinessRuleException("Product base premium must be greater than 0"); //400
        }
        
        int vehicleAge = startDate.getYear() - v.getManufacturingYear();
        if (vehicleAge < 0) {
            throw new BusinessRuleException("Vehicle manufacturing year cannot be after policy start year");
        }
    
        //calculate extra money perc based on vehicles age
        BigDecimal surchargePerc= BigDecimal.ZERO;
        if (vehicleAge >=0 && vehicleAge <=3){
            surchargePerc = new BigDecimal("0.05");
        }
        else if (vehicleAge >=4 && vehicleAge <=7){
            surchargePerc = new BigDecimal("0.1");
        }
        else if (vehicleAge >=8 && vehicleAge <=12){
            surchargePerc = new BigDecimal("0.2");
        }
        else if (vehicleAge >=13 && vehicleAge <=16){
            surchargePerc = new BigDecimal("0.3");
        }
        else if (vehicleAge >=17 && vehicleAge <=20){
            surchargePerc = new BigDecimal("0.4");
        }
        else{
            surchargePerc = new BigDecimal("0.5");
        }
        

        BigDecimal finalPremium = p.getBasePremium().multiply(BigDecimal.ONE.add(surchargePerc))
                                    .setScale(2, RoundingMode.HALF_UP);
            
        return finalPremium;
    }
    
}
