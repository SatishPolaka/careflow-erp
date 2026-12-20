package com.careflow.contract.mapper;

import com.careflow.contract.domain.entity.*;
import com.careflow.contract.dto.response.*;

public class ContractMapper {
    public static ContractItemResponse toItem(ContractItem i) {
        return new ContractItemResponse(
                i.getId(), i.getProductId(), i.getProductCode(), i.getProductName(),
                i.getUnitPrice(), i.getMaxQuantity()
        );
    }
    public static ContractStatusHistoryResponse toHistory(ContractStatusHistory h) {
        return new ContractStatusHistoryResponse(
                h.getId(), h.getFromStatus(), h.getToStatus(), h.getRemarks(), h.getChangedAt(), h.getChangedBy()
        );
    }
    public static ContractSummaryResponse toSummary(Contract c) {
        return new ContractSummaryResponse(
                c.getId(), c.getContractNumber(), c.getCustomerId(), c.getCustomerName(),
                c.getContractName(), c.getStartDate(), c.getEndDate(), c.getStatus(),
                c.getVolumeDiscountPercentage(), c.getItems().size()
        );
    }
    public static ContractResponse toDetail(Contract c) {
        return new ContractResponse(
                c.getId(), c.getContractNumber(), c.getCustomerId(), c.getCustomerName(),
                c.getContractName(), c.getStartDate(), c.getEndDate(), c.getStatus(),
                c.getVolumeDiscountPercentage(), c.getMinOrderValue(),
                c.getPaymentTerms(), c.getNotes(),
                c.getCreatedAt(), c.getUpdatedAt(),
                c.getItems().stream().map(ContractMapper::toItem).toList(),
                c.getStatusHistory().stream().map(ContractMapper::toHistory).toList()
        );
    }
}