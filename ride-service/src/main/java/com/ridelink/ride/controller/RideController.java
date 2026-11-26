package com.ridelink.ride.controller;

import com.ridelink.ride.dto.*;
import com.ridelink.ride.service.RideService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService service;

    public RideController(RideService service) { this.service = service; }

    private String role(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst().orElse("USER");
    }

    @PostMapping("/estimate")
    public ResponseEntity<FareEstimateResponse> estimate(@RequestBody FareEstimateRequest req) {
        return ResponseEntity.ok(service.estimate(req));
    }

    @PostMapping
    public ResponseEntity<RideResponse> request(Authentication auth, @RequestBody RideRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.requestRide(auth.getName(), req));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<RideResponse> accept(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(service.acceptRide(id, auth.getName()));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<RideResponse> start(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(service.startRide(id, auth.getName()));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<RideResponse> complete(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(service.completeRide(id, auth.getName()));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<RideResponse> cancel(Authentication auth, @PathVariable String id,
                                                @RequestBody(required = false) Map<String, String> body) {
        String reason = body == null ? null : body.get("reason");
        return ResponseEntity.ok(service.cancelRide(id, auth.getName(), reason));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RideResponse> get(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(service.get(id, auth.getName(), role(auth)));
    }

    @GetMapping("/my")
    public ResponseEntity<List<RideResponse>> my(Authentication auth) {
        return ResponseEntity.ok(service.myRides(auth.getName(), role(auth)));
    }
}