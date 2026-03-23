package com.matawan.nice_api.controller;

import com.matawan.nice_api.exceptions.BusinessException;
import com.matawan.nice_api.model.dto.request.TeamRequestDTO;
import com.matawan.nice_api.model.dto.response.TeamResponseDTO;
import com.matawan.nice_api.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teams")
public class TeamController {
    @Autowired
    private TeamService teamService;

    @GetMapping
    public ResponseEntity<Page<TeamResponseDTO>> getAllTeams(Pageable pageable) {
        return new ResponseEntity<>(teamService.getAllTeams(pageable), HttpStatus.OK);

    }
    @PostMapping
    public ResponseEntity<?> createTeam(@Valid @RequestBody TeamRequestDTO dto) {
        try {
            return new ResponseEntity<>(teamService.createTeam(dto), HttpStatus.CREATED);
        } catch (BusinessException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

}
