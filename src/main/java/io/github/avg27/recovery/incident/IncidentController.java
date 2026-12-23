package io.github.avg27.recovery.incident;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** TODO: 조회 권한 검증 (NFR-SEC-03), 필터 (FR-UI-01) */
@RestController
@RequestMapping("/incidents")
class IncidentController {

    private static final int LIMIT = 100;

    private final IncidentRepository incidents;

    IncidentController(IncidentRepository incidents) {
        this.incidents = incidents;
    }

    @GetMapping
    List<Incident> list() {
        return incidents.findRecent(LIMIT);
    }

    @GetMapping("/{id}")
    Incident get(@PathVariable long id) {
        return incidents.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "장애를 찾을 수 없어요: " + id));
    }
}
