package com.matawan.nice_api.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeamResponseDTO {
    private Long id;

    private String teamName;

    private String acronym;

    private BigDecimal budgetInitial;

    private BigDecimal budgetUtilise;

    private BigDecimal budgetRestant;

    private List<PlayerResponseDTO> players;
}
