package com.pharmacy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * Sale Order Request DTO
 */
@Data
public class SaleRequest {
    
    private String remark;
    
    @NotEmpty(message = "Sale items are required")
    @Valid
    private List<SaleItemRequest> items;
    
    @Data
    public static class SaleItemRequest {
        
        @NotNull(message = "Medicine is required")
        private Long medicineId;
        
        @NotNull(message = "Quantity is required")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        private BigDecimal unitPrice;
    }
}
