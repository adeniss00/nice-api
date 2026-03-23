package com.matawan.nice_api.controller;

import com.matawan.nice_api.model.dto.request.TeamRequestDTO;
import com.matawan.nice_api.model.entity.Team;
import com.matawan.nice_api.repositories.TeamRepository;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeamControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private TeamRepository teamRepository;

    private EasyRandom easyRandom;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        teamRepository.deleteAll();
        EasyRandomParameters parameters = new EasyRandomParameters()
                .stringLengthRange(5, 15)
                .collectionSizeRange(0, 0)
                .randomize(BigDecimal.class, () -> BigDecimal.valueOf(new EasyRandom().nextInt(1000, 1000000)));

        easyRandom = new EasyRandom(parameters);
    }

    @Test
    void shouldCreateTeam_withoutPlayers() throws Exception {
        TeamRequestDTO request = easyRandom.nextObject(TeamRequestDTO.class);
        request.setPlayers(List.of());

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.teamName").value(request.getTeamName()))
                .andExpect(jsonPath("$.acronym").value(request.getAcronym()))
                .andExpect(jsonPath("$.budgetInitial").value(request.getBudgetInitial().doubleValue()))
                .andExpect(jsonPath("$.players").isEmpty());

        assertThat(teamRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldReturn400_whenNameIsMissing() throws Exception {
        TeamRequestDTO request = easyRandom.nextObject(TeamRequestDTO.class);
        request.setTeamName("");

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400_whenBudgetIsMissing() throws Exception {
        TeamRequestDTO request = easyRandom.nextObject(TeamRequestDTO.class);
        request.setBudgetInitial(BigDecimal.ZERO);

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnPaginatedTeams() throws Exception {
        saveTeam("Nice", "OGCN", 50000);
        saveTeam("Paris", "PSG", 200000);
        saveTeam("Marseille", "OM", 80000);

        mockMvc.perform(get("/teams")
                        .param("page", "0")
                        .param("size", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldReturnTeamsSortedByName() throws Exception {
        saveTeam("PSG", "PSG", 200000);
        saveTeam("Monaco", "ASM", 90000);
        saveTeam("Nice", "OGCN", 50000);

        mockMvc.perform(get("/teams")
                        .param("sort", "name,asc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].teamName").value("Monaco"))
                .andExpect(jsonPath("$.content[1].teamName").value("Nice"))
                .andExpect(jsonPath("$.content[2].teamName").value("PSG"));
    }

    @Test
    void shouldReturnTeamsSortedByBudgetDesc() throws Exception {
        saveTeam("Nice", "OGCN", 50000);
        saveTeam("PSG", "PSG", 200000);
        saveTeam("Monaco", "ASM", 90000);

        mockMvc.perform(get("/teams")
                        .param("sort", "budgetInitial,desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].budgetInitial").value(200000))
                .andExpect(jsonPath("$.content[1].budgetInitial").value(90000))
                .andExpect(jsonPath("$.content[2].budgetInitial").value(50000));
    }

    private void saveTeam(String name, String acronym, double budget) {
        teamRepository.save(Team.builder()
                .name(name)
                .acronym(acronym)
                .budgetInitial(BigDecimal.valueOf(budget))
                .build());
    }
}



