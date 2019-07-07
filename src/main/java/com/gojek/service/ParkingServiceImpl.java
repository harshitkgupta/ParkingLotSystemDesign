package com.gojek.service;

import com.gojek.constants.Constant;
import com.gojek.dao.MemoryParkingDAOImpl;
import com.gojek.dao.ParkingDAO;
import com.gojek.exception.ErrorCode;
import com.gojek.exception.ParkingException;
import com.gojek.model.Vehicle;
import com.gojek.strategy.ClosestParkingStrategy;

import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ParkingServiceImpl implements ParkingService{
    private ParkingDAO<Vehicle> dataManager = null;

    private ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public void createParkingLot(int capacity) throws ParkingException {
        if (dataManager != null)
            throw new ParkingException(ErrorCode.PARKING_ALREADY_EXIST.getMessage());

        this.dataManager = MemoryParkingDAOImpl.getInstance(capacity, new ClosestParkingStrategy());
        System.out.println("Created a parking lot with " + capacity + " slots");
    }

    @Override
    public Optional<Integer> park(Vehicle vehicle) throws ParkingException {
        Optional<Integer> value = Optional.empty();
        lock.writeLock().lock();
        validateParkingLot();
        try
        {
            value = Optional.of(dataManager.parkCar(vehicle));
            if (value.get() == Constant.NOT_AVAILABLE)
                System.out.println("Sorry, parking lot is full");
            else if (value.get() == Constant.VEHICLE_ALREADY_EXIST)
                System.out.println("Sorry, vehicle is already parked.");
            else
                System.out.println("Allocated slot number: " + value.get());
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.writeLock().unlock();
        }

        return value;
    }

    @Override
    public void unPark(int slotNumber) throws ParkingException {
        lock.writeLock().lock();
        validateParkingLot();
        try
        {

            if (dataManager.leaveCar(slotNumber))
                System.out.println("Slot number " + slotNumber + " is free");
            else
                System.out.println("Slot number is Empty Already.");
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.INVALID_VALUE.getMessage().replace("{variable}", "slot_number"), e);
        }
        finally
        {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void getStatus() throws ParkingException {
        lock.readLock().lock();
        validateParkingLot();
        try
        {
            System.out.println("Slot No.    Registration No    Colour");
            List<String> statusList = dataManager.getStatus();
            if (statusList.size() == 0)
                System.out.println("Sorry, parking lot is empty.");
            else
            {
                for (String statusSting : statusList)
                {
                    System.out.println(statusSting);
                }
            }
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Integer> getAvailableSlotsCount() throws ParkingException {
        lock.readLock().lock();
        validateParkingLot();
        Optional<Integer> value = Optional.empty();
        try
        {
            value = Optional.of(dataManager.getAvailableSlotsCount());
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.readLock().unlock();
        }
        return value;
    }

    @Override
    public void getRegNumberForColor(String color) throws ParkingException {
        lock.readLock().lock();
        validateParkingLot();
        try
        {
            List<String> registrationList = dataManager.getRegNumberForColor( color);
            if (registrationList.size() == 0)
                System.out.println("Not Found");
            else
                System.out.println(String.join(", ", registrationList));
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.readLock().unlock();
        }
    }

    @Override
    public void getSlotNumbersFromColor(String color) throws ParkingException {
        lock.readLock().lock();
        validateParkingLot();
        try
        {
            List<Integer> slotList = dataManager.getSlotNumbersFromColor(color);
            if (slotList.size() == 0) {
                System.out.print("Not found");
                return;
            }
            StringJoiner joiner = new StringJoiner(", ");
            for (Integer slot : slotList)
            {
                joiner.add(slot + "");
            }
            System.out.println(joiner.toString());
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.readLock().unlock();
        }
    }

    @Override
    public int getSlotNoFromRegistrationNo(String registrationNo) throws ParkingException {
        int value = -1;
        lock.readLock().lock();
        validateParkingLot();
        try
        {
            value = dataManager.getSlotNoFromRegistrationNo(registrationNo);
            System.out.println(value != -1 ? value : "Not found");
        }
        catch (Exception e)
        {
            throw new ParkingException(ErrorCode.PROCESSING_ERROR.getMessage(), e);
        }
        finally
        {
            lock.readLock().unlock();
        }
        return value;
    }

    @Override
    public void doCleanup() {
        if (dataManager != null)
            dataManager.cleanUp();
    }

    private void validateParkingLot() throws ParkingException
    {
        if (dataManager == null)
        {
            throw new ParkingException(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage());
        }
    }
}
