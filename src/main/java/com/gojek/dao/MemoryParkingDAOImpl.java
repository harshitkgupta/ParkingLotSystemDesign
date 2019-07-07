package com.gojek.dao;

import com.gojek.constants.Constant;
import com.gojek.model.Vehicle;
import com.gojek.strategy.ClosestParkingStrategy;
import com.gojek.strategy.ParkingStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class MemoryParkingDAOImpl<T extends Vehicle> implements ParkingDAO<T> {
    private AtomicInteger	capacity		= new AtomicInteger();
    private AtomicInteger	availability	= new AtomicInteger();
    // Allocation Strategy for parking
    private ParkingStrategy parkingStrategy;
    // this is per slot - vehicle
    private Map<Integer, Optional<T>> slotVehicleMap;

    @SuppressWarnings("rawtypes")
    private static MemoryParkingDAOImpl instance = null;

    @SuppressWarnings("unchecked")
    public static <T extends Vehicle> MemoryParkingDAOImpl<T> getInstance(int capacity, ParkingStrategy parkingStrategy)
    {
        if (instance == null)
        {
            synchronized (MemoryParkingDAOImpl.class)
            {
                if (instance == null)
                {
                    instance = new MemoryParkingDAOImpl<T>(capacity, parkingStrategy);
                }
            }
        }
        return instance;
    }
    private MemoryParkingDAOImpl(int capacity, ParkingStrategy parkingStrategy)
    {
        this.capacity.set(capacity);
        this.availability.set(capacity);
        this.parkingStrategy = parkingStrategy;
        if (parkingStrategy == null)
            parkingStrategy = new ClosestParkingStrategy();

        slotVehicleMap = new ConcurrentHashMap<>();
        for (int i = 1; i <= capacity; i++)
        {
            slotVehicleMap.put(i, Optional.empty());
            parkingStrategy.add(i);
        }
    }



    @Override
    public int parkCar(T vehicle) {
        int availableSlot;
        if (availability.get() == 0)
        {
            return Constant.NOT_AVAILABLE;
        }
        else
        {
            availableSlot = parkingStrategy.getSlot();
            if (slotVehicleMap.containsValue(Optional.of(vehicle)))
                return Constant.VEHICLE_ALREADY_EXIST;

            slotVehicleMap.put(availableSlot, Optional.of(vehicle));
            availability.decrementAndGet();
            parkingStrategy.removeSlot(availableSlot);
        }
        return availableSlot;
    }

    @Override
    public boolean leaveCar(int slotNumber) {
        if (!slotVehicleMap.get(slotNumber).isPresent()) // Slot already empty
            return false;
        availability.incrementAndGet();
        parkingStrategy.add(slotNumber);
        slotVehicleMap.put(slotNumber, Optional.empty());
        return true;
    }

    @Override
    public List<String> getStatus() {
        List<String> statusList = new ArrayList<>();
        for (int i = 1; i <= capacity.get(); i++)
        {
            Optional<T> vehicle = slotVehicleMap.get(i);
            if (vehicle.isPresent())
            {
                statusList.add(i + "           " + vehicle.get().getNumber() + "      " + vehicle.get().getColor());
            }
        }
        return statusList;
    }

    @Override
    public List<String> getRegNumberForColor(String color) {
        List<String> statusList = new ArrayList<>();
        for (int i = 1; i <= capacity.get(); i++)
        {
            Optional<T> vehicle = slotVehicleMap.get(i);
            if (vehicle.isPresent() && color.equalsIgnoreCase(vehicle.get().getColor()))
            {
                statusList.add(vehicle.get().getNumber());
            }
        }
        return statusList;
    }

    @Override
    public List<Integer> getSlotNumbersFromColor(String color) {
        List<Integer> slotList = new ArrayList<>();
        for (int i = 1; i <= capacity.get(); i++)
        {
            Optional<T> vehicle = slotVehicleMap.get(i);
            if (vehicle.isPresent() && color.equalsIgnoreCase(vehicle.get().getColor()))
            {
                slotList.add(i);
            }
        }
        return slotList;
    }

    @Override
    public int getSlotNoFromRegistrationNo(String registrationNo) {
        int result = Constant.NOT_FOUND;
        for (int i = 1; i <= capacity.get(); i++)
        {
            Optional<T> vehicle = slotVehicleMap.get(i);
            if (vehicle.isPresent() && registrationNo.equalsIgnoreCase(vehicle.get().getNumber()))
            {
                result = i;
            }
        }
        return result;
    }

    @Override
    public int getAvailableSlotsCount() {
        return availability.get();
    }

    @Override
    public void cleanUp() {
        this.capacity = new AtomicInteger();
        this.availability = new AtomicInteger();
        this.parkingStrategy = null;
        this.slotVehicleMap = null;
        instance = null;
    }
}
