package cl.duoc.clorocontrol.measurements.controller;

import cl.duoc.clorocontrol.measurements.dto.MeasurementRequest;
import cl.duoc.clorocontrol.measurements.dto.MeasurementResponse;
import cl.duoc.clorocontrol.measurements.security.AuthenticatedUser;
import cl.duoc.clorocontrol.measurements.service.MeasurementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/measurements")
public class MeasurementController {
    private final MeasurementService service;
    public MeasurementController(MeasurementService service) { this.service = service; }

    @GetMapping
    public List<MeasurementResponse> findAll(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.findAll(user).stream().map(MeasurementResponse::from).toList();
    }

    @GetMapping("/{clientId}")
    public MeasurementResponse findById(@PathVariable String clientId,
                                        @AuthenticationPrincipal AuthenticatedUser user) {
        return MeasurementResponse.from(service.findByClientId(clientId, user));
    }

    @PostMapping
    public ResponseEntity<MeasurementResponse> create(@Valid @RequestBody MeasurementRequest request,
                                                       @AuthenticationPrincipal AuthenticatedUser user) {
        var result = service.create(request, user);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(MeasurementResponse.from(result.entity()));
    }

    @PutMapping("/{clientId}")
    public MeasurementResponse update(@PathVariable String clientId,
                                      @Valid @RequestBody MeasurementRequest request,
                                      @AuthenticationPrincipal AuthenticatedUser user) {
        return MeasurementResponse.from(service.update(clientId, request, user));
    }

    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> delete(@PathVariable String clientId,
                                       @AuthenticationPrincipal AuthenticatedUser user) {
        service.delete(clientId, user);
        return ResponseEntity.noContent().build();
    }
}
