package com.gojek.service;

import com.gojek.exception.ParkingException;
import com.gojek.model.Vehicle;

import java.util.Optional;

public interface ParkingService {
        void createParkingLot(int capacity) throws ParkingException;

        Optional<Integer> park(Vehicle vehicle) throws ParkingException;

        void unPark(int slotNumber) throws ParkingException;

        void getStatus() throws ParkingException;

        Optional<Integer> getAvailableSlotsCount() throws ParkingException;

        void getRegNumberForColor(String color) throws ParkingException;

        void getSlotNumbersFromColor(String colour) throws ParkingException;

        int getSlotNoFromRegistrationNo(String registrationNo) throws ParkingException;

        void doCleanup();
}
