package com.pharmacy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Purchase Order Request DTO
 */
@Data
public class PurchaseRequest {
    
    @NotNull(message = "Supplier is required")
    private Long supplierId;
    
    private String remark;
    
    @NotEmpty(message = "Purchase items are required")
    @Valid
    private List<PurchaseItemRequest> items;
    
    @Data
    public static class PurchaseItemRequest {
        
        @NotNull(message = "Medicine is required")
        private Long medicineId;
        
        @NotNull(message = "Quantity is required")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        private BigDecimal unitPrice;
        
        private String batchNo;
        
        private LocalDate productionDate;
        
        private LocalDate expiryDate;
    }
}
