package com.ashutosh.uber.controller;

import com.ashutosh.uber.dto.CreateRideRequest;
import com.ashutosh.uber.model.Ride;
import com.ashutosh.uber.service.CustomUserDetails;
import com.ashutosh.uber.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    @Autowired
    private RideService rideService;

    private String getUserId() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @PostMapping("/rides")
    public ResponseEntity<Ride> createRide(@Valid @RequestBody CreateRideRequest createRideRequest) {
        Ride ride = rideService.createRide(createRideRequest, getUserId());
        return ResponseEntity.ok(ride);
    }

    @GetMapping("/driver/rides/requests")
    public ResponseEntity<List<Ride>> getPendingRides() {
        List<Ride> rides = rideService.getPendingRides();
        return ResponseEntity.ok(rides);
    }

    @PostMapping("/driver/rides/{rideId}/accept")
    public ResponseEntity<Ride> acceptRide(@PathVariable String rideId) {
        Ride ride = rideService.acceptRide(rideId, getUserId());
        return ResponseEntity.ok(ride);
    }

    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable String rideId) {
        Ride ride = rideService.completeRide(rideId, getUserId());
        return ResponseEntity.ok(ride);
    }

    @GetMapping("/user/rides")
    public ResponseEntity<List<Ride>> getUserRides() {
        List<Ride> rides = rideService.getUserRides(getUserId());
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/rides/{rideId}")
    public ResponseEntity<Ride> getRideById(@PathVariable String rideId) {
        Ride ride = rideService.getRideById(rideId, getUserId());
        return ResponseEntity.ok(ride);
    }
}