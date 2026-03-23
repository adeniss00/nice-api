package com.matawan.nice_api.service;

import com.matawan.nice_api.exceptions.BusinessException;
import com.matawan.nice_api.model.dto.request.PlayerRequestDTO;
import com.matawan.nice_api.model.dto.request.TeamRequestDTO;
import com.matawan.nice_api.model.dto.response.TeamResponseDTO;
import com.matawan.nice_api.model.entity.Player;
import com.matawan.nice_api.model.entity.Team;
import com.matawan.nice_api.repositories.TeamRepository;
import com.matawan.nice_api.utils.Helper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
public class TeamService {
    @Autowired
    TeamRepository teamRepository;

    @Autowired
    Helper helper;

    public Page<TeamResponseDTO> getAllTeams(Pageable pageable){
        Page<Team> teamsFromDB = teamRepository.findAll(pageable);
        return teamsFromDB.map(team ->
                helper.convertTeamToResponseDTO(team)
        );
    }
    /**
     * Crée une nouvelle équipe et ses joueurs associés après validations métier.
     * Processus de validation :
     * <ul>
     * <li>Vérifie l'unicité du nom et de l'acronyme.</li>
     * <li>Vérifie que le coût total des joueurs ne dépasse pas le budget initial.</li>
     * </ul>
     * * @param dto Les données de l'équipe à créer.
     * @return Le DTO de l'équipe créée et sauvegardée.
     * @throws BusinessException Si le nom/acronyme existe déjà, ou si le budget est insuffisant.
     */
    @Transactional
    public TeamResponseDTO createTeam(TeamRequestDTO dto) throws BusinessException {
        if (teamRepository.findByName(dto.getTeamName()).isPresent()) {
            throw new BusinessException("Team avec ce nom existe déjà");
        }

        if (teamRepository.findByAcronym(dto.getAcronym()).isPresent()) {
            throw new BusinessException("Team avec cet acronym existe déjà");
        }

        var newTeam  = Team.builder()
                .name(dto.getTeamName())
                .acronym(dto.getAcronym())
                .budgetInitial(dto.getBudgetInitial())
                .players(new ArrayList<>()).build();

        if (dto.getPlayers() != null && !dto.getPlayers().isEmpty()) {

            BigDecimal budgetTotal = BigDecimal.ZERO;
            for (PlayerRequestDTO playerRequestDTO : dto.getPlayers()) {
                BigDecimal coutAcquisition = playerRequestDTO.getCoutAcquisition();
                if (coutAcquisition != null) {
                    budgetTotal = budgetTotal.add(coutAcquisition);
                }
            }

            if (budgetTotal.compareTo(newTeam.getBudgetInitial()) > 0) {
                throw new BusinessException("Budget insuffisant. Total joueurs: " + budgetTotal);
            }

            for (PlayerRequestDTO playerDTO : dto.getPlayers()) {
                var newPlayer = getPlayer(playerDTO, newTeam);
                newTeam.getPlayers().add(newPlayer);
            }
        }

        Team savedTeam = teamRepository.save(newTeam);

        return helper.convertTeamToResponseDTO(savedTeam);
    }

    private static Player getPlayer(PlayerRequestDTO playerDTO, Team newTeam) {
        return Player.builder()
                .name(playerDTO.getName())
                .position(playerDTO.getPosition())
                .numero(playerDTO.getNumero())
                .coutAcquisition(playerDTO.getCoutAcquisition())
                .team(newTeam).build();
    }
}
