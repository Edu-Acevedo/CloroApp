package cl.duoc.clorocontrol.actions.controller;

import cl.duoc.clorocontrol.actions.dto.CorrectiveActionRequest;
import cl.duoc.clorocontrol.actions.dto.CorrectiveActionResponse;
import cl.duoc.clorocontrol.actions.security.AuthenticatedUser;
import cl.duoc.clorocontrol.actions.service.CorrectiveActionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/actions")
public class CorrectiveActionController {
    private final CorrectiveActionService service;
    public CorrectiveActionController(CorrectiveActionService service) { this.service = service; }

    @GetMapping
    public List<CorrectiveActionResponse> findAll(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.findAll(user).stream().map(CorrectiveActionResponse::from).toList();
    }

    @GetMapping("/{clientId}")
    public CorrectiveActionResponse findById(@PathVariable String clientId,
                                               @AuthenticationPrincipal AuthenticatedUser user) {
        return CorrectiveActionResponse.from(service.findByClientId(clientId, user));
    }

    @PostMapping
    public ResponseEntity<CorrectiveActionResponse> create(@Valid @RequestBody CorrectiveActionRequest request,
                                                            @AuthenticationPrincipal AuthenticatedUser user) {
        var result = service.create(request, user);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(CorrectiveActionResponse.from(result.entity()));
    }

    @PutMapping("/{clientId}")
    public CorrectiveActionResponse update(@PathVariable String clientId,
                                           @Valid @RequestBody CorrectiveActionRequest request,
                                           @AuthenticationPrincipal AuthenticatedUser user) {
        return CorrectiveActionResponse.from(service.update(clientId, request, user));
    }

    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> delete(@PathVariable String clientId,
                                       @AuthenticationPrincipal AuthenticatedUser user) {
        service.delete(clientId, user);
        return ResponseEntity.noContent().build();
    }
}
