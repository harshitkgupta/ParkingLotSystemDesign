package com.gojek.dao;

import com.gojek.model.Vehicle;

import java.util.List;

public interface ParkingDAO <T extends Vehicle> {
    public int parkCar(T vehicle);

    public boolean leaveCar(int slotNumber);

    public List<String> getStatus();

    public List<String> getRegNumberForColor(String color);

    public List<Integer> getSlotNumbersFromColor(String colour);

    public int getSlotNoFromRegistrationNo(String registrationNo);

    public int getAvailableSlotsCount();

    public void cleanUp();
}