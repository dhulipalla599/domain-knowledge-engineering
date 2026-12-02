package com.dke.airline.crew_scheduling.api;

import com.dke.airline.crew_scheduling.service.CrewScheduleService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CrewScheduleController {

    private final CrewScheduleService service;

    public CrewScheduleController(CrewScheduleService service) {
        this.service = service;
    }

    @PostMapping("/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assign(@Valid @RequestBody AssignRequest request) {
        return AssignmentResponse.from(service.assign(request.crewId(), request.pairingCode()));
    }

    @PostMapping("/assignments/{id}/publish")
    public AssignmentResponse publish(@PathVariable UUID id) {
        return AssignmentResponse.from(service.publish(id));
    }

    @PostMapping("/assignments/{id}/acknowledge")
    public AssignmentResponse acknowledge(@PathVariable UUID id) {
        return AssignmentResponse.from(service.acknowledge(id));
    }

    @DeleteMapping("/assignments/{id}")
    public AssignmentResponse remove(@PathVariable UUID id,
                                     @RequestParam(defaultValue = "unspecified") String reason) {
        return AssignmentResponse.from(service.remove(id, reason));
    }

    @GetMapping("/crew/{crewId}/roster")
    public List<AssignmentResponse> roster(@PathVariable String crewId) {
        return service.roster(crewId).stream().map(AssignmentResponse::from).toList();
    }
}
