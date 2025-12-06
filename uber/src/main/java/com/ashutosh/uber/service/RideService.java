package com.ashutosh.uber.service;

import com.ashutosh.uber.dto.CreateRideRequest;
import com.ashutosh.uber.exception.BadRequestException;
import com.ashutosh.uber.exception.NotFoundException;
import com.ashutosh.uber.exception.UnauthorizedException;
import com.ashutosh.uber.model.Ride;
import com.ashutosh.uber.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    public Ride createRide(CreateRideRequest createRideRequest, String userId) {
        Ride ride = new Ride();
        ride.setUserId(userId);
        ride.setPickupLocation(createRideRequest.getPickupLocation());
        ride.setDropLocation(createRideRequest.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());
        return rideRepository.save(ride);
    }

    public List<Ride> getPendingRides() {
        return rideRepository.findByStatus("REQUESTED");
    }

    public Ride acceptRide(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in REQUESTED state");
        }

        ride.setDriverId(driverId);
        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId, String userId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getUserId().equals(userId) && (ride.getDriverId() == null || !ride.getDriverId().equals(userId))) {
            throw new UnauthorizedException("You are not authorized to complete this ride");
        }

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in ACCEPTED state");
        }

        ride.setStatus("COMPLETED");
        return rideRepository.save(ride);
    }

    public List<Ride> getUserRides(String userId) {
        return rideRepository.findByUserId(userId);
    }

    public Ride getRideById(String rideId, String userId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getUserId().equals(userId) && (ride.getDriverId() == null || !ride.getDriverId().equals(userId))) {
            throw new UnauthorizedException("You are not authorized to view this ride");
        }

        return ride;
    }
}