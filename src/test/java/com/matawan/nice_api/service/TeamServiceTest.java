package com.matawan.nice_api.service;

import com.matawan.nice_api.exceptions.BusinessException;
import com.matawan.nice_api.model.dto.request.PlayerRequestDTO;
import com.matawan.nice_api.model.dto.request.TeamRequestDTO;
import com.matawan.nice_api.model.dto.response.TeamResponseDTO;
import com.matawan.nice_api.model.entity.Team;
import com.matawan.nice_api.repositories.TeamRepository;
import com.matawan.nice_api.utils.Helper;
import org.jeasy.random.EasyRandom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeamServiceTest {
    @Mock
    TeamRepository teamRepository;
    @Mock
    Helper helper;
    @InjectMocks
    TeamService teamService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        factory = new EasyRandom();
    }

    private EasyRandom factory;


    @Test
    void getAllTeams_Success() {
        Pageable pageable = Pageable.unpaged();
        List<Team> teams = List.of(factory.nextObject(Team.class));
        Page<Team> page = new PageImpl<>(teams);

        when(teamRepository.findAll(pageable)).thenReturn(page);
        when(helper.convertTeamToResponseDTO(any())).thenReturn(new TeamResponseDTO());

        Page<TeamResponseDTO> result = teamService.getAllTeams(pageable);

        assertNotNull(result);
        verify(teamRepository).findAll(pageable);
    }

    @Test
    void createTeam_ThrowsException_WhenNameExists() {
        TeamRequestDTO dto = factory.nextObject(TeamRequestDTO.class);
        when(teamRepository.findByName(dto.getTeamName())).thenReturn(Optional.of(new Team()));

        assertThrows(BusinessException.class, () -> teamService.createTeam(dto));
    }

    @Test
    void createTeam_ThrowsException_WhenAcronymExists() {
        TeamRequestDTO dto = factory.nextObject(TeamRequestDTO.class);
        when(teamRepository.findByName(dto.getAcronym())).thenReturn(Optional.empty());
        when(teamRepository.findByAcronym(dto.getTeamName())).thenReturn(Optional.of(new Team()));

        assertThrows(BusinessException.class, () -> teamService.createTeam(dto));
    }

    @Test
    void createTeam_ThrowsException_WhenBudgetInsufficient() {
        TeamRequestDTO dto = factory.nextObject(TeamRequestDTO.class);
        dto.setBudgetInitial(new BigDecimal("100"));
        PlayerRequestDTO expensivePlayer = factory.nextObject(PlayerRequestDTO.class);
        expensivePlayer.setCoutAcquisition(new BigDecimal("200"));
        dto.setPlayers(List.of(expensivePlayer));

        when(teamRepository.findByName(any())).thenReturn(Optional.empty());
        when(teamRepository.findByAcronym(any())).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> teamService.createTeam(dto));
    }

    @Test
    void createTeam_Success_WithoutPlayers() {
        TeamRequestDTO dto = factory.nextObject(TeamRequestDTO.class);
        dto.setPlayers(Collections.emptyList());

        when(teamRepository.findByName(any())).thenReturn(Optional.empty());
        when(teamRepository.findByAcronym(any())).thenReturn(Optional.empty());
        when(teamRepository.save(any())).thenReturn(new Team());
        when(helper.convertTeamToResponseDTO(any())).thenReturn(new TeamResponseDTO());

        TeamResponseDTO result = teamService.createTeam(dto);

        assertNotNull(result);
        verify(teamRepository).save(any());
    }

    @Test
    void createTeam_Success_WithPlayersAndBudgetOk() {
        TeamRequestDTO dto = factory.nextObject(TeamRequestDTO.class);
        dto.setBudgetInitial(new BigDecimal("1000"));
        PlayerRequestDTO player = factory.nextObject(PlayerRequestDTO.class);
        player.setCoutAcquisition(new BigDecimal("100"));
        dto.setPlayers(List.of(player));

        when(teamRepository.findByName(any())).thenReturn(Optional.empty());
        when(teamRepository.findByAcronym(any())).thenReturn(Optional.empty());
        when(teamRepository.save(any())).thenReturn(new Team());
        when(helper.convertTeamToResponseDTO(any())).thenReturn(new TeamResponseDTO());

        TeamResponseDTO result = teamService.createTeam(dto);

        assertNotNull(result);
        verify(teamRepository).save(any());
    }
}

