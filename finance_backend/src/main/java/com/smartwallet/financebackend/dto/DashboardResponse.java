package com.smartwallet.financebackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardResponse {
    private Double soldeTotal;
    private Double revenusDuMois;
    private Double depensesDuMois;
}