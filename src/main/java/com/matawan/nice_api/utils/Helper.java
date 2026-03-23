package com.matawan.nice_api.utils;

import com.matawan.nice_api.model.dto.response.PlayerResponseDTO;
import com.matawan.nice_api.model.dto.response.TeamResponseDTO;
import com.matawan.nice_api.model.entity.Player;
import com.matawan.nice_api.model.entity.Team;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Component
public class Helper {
    public TeamResponseDTO convertTeamToResponseDTO(Team teamEntity) {
        BigDecimal budgetSpent = calculateSpentBudget(teamEntity);

        BigDecimal budgetRemaining = teamEntity.getBudgetInitial().subtract(budgetSpent);

        TeamResponseDTO responseDTO = TeamResponseDTO.builder()
                .id(teamEntity.getId())
                .teamName(teamEntity.getName())
                .acronym(teamEntity.getAcronym())
                .budgetInitial(teamEntity.getBudgetInitial())
                .budgetUtilise(budgetSpent)
                .budgetRestant(budgetRemaining)
                .build();

        if (teamEntity.getPlayers() != null) {
            List<PlayerResponseDTO> playerResponseDTOs = new ArrayList<>();
            for (Player player : teamEntity.getPlayers()) {
                PlayerResponseDTO playerResponseDTO = convertPlayerToResponseDTO(player);
                playerResponseDTOs.add(playerResponseDTO);
            }
            responseDTO.setPlayers(playerResponseDTOs);
        }

        return responseDTO;
    }

    private BigDecimal calculateSpentBudget(Team teamEntity) {
        if (teamEntity.getPlayers() == null || teamEntity.getPlayers().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal acc = BigDecimal.ZERO;
        for (Player player : teamEntity.getPlayers()) {
            BigDecimal coutAcquisition = player.getCoutAcquisition();
            if (coutAcquisition != null) {
                acc = acc.add(coutAcquisition);
            }
        }
        return acc;
    }
    public PlayerResponseDTO convertPlayerToResponseDTO(Player playerEntity) {
        if (playerEntity == null) {
            return null;
        }

        return PlayerResponseDTO.builder()
                .id(playerEntity.getId())
                .name(playerEntity.getName())
                .position(playerEntity.getPosition())
                .numero(playerEntity.getNumero())
                .coutAcquisition(playerEntity.getCoutAcquisition())
                .build();
    }
}
