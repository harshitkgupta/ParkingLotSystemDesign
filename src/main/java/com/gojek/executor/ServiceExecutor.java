package com.gojek.executor;

import com.gojek.constants.Constant;
import com.gojek.exception.ErrorCode;
import com.gojek.exception.ParkingException;
import com.gojek.model.Car;
import com.gojek.service.ParkingService;

public class ServiceExecutor {
    private ParkingService parkingService;

    public void setParkingService(ParkingService parkingService)
    {
        this.parkingService = parkingService;
    }

    public void execute(String input) throws ParkingException
    {
        String[] inputs = input.split(" ");
        String key = inputs[0];
        switch (key)
        {
            case Constant.CREATE_PARKING_LOT:
                try
                {
                    int capacity = Integer.parseInt(inputs[1]);
                    parkingService.createParkingLot(capacity);
                }
                catch (NumberFormatException e)
                {
                    throw new ParkingException(ErrorCode.INVALID_VALUE.getMessage().replace("{variable}", "capacity"));
                }
                break;
            case Constant.PARK:
                parkingService.park(new Car(inputs[1], inputs[2]));
                break;
            case Constant.LEAVE:
                try
                {
                    int slotNumber = Integer.parseInt(inputs[1]);
                    parkingService.unPark(slotNumber);
                }
                catch (NumberFormatException e)
                {
                    throw new ParkingException(
                            ErrorCode.INVALID_VALUE.getMessage().replace("{variable}", "slot_number"));
                }
                break;
            case Constant.STATUS:
                parkingService.getStatus();
                break;
            case Constant.REG_NUMBER_FOR_CARS_WITH_COLOR:
                parkingService.getRegNumberForColor(inputs[1]);
                break;
            case Constant.SLOTS_NUMBER_FOR_CARS_WITH_COLOR:
                parkingService.getSlotNumbersFromColor(inputs[1]);
                break;
            case Constant.SLOTS_NUMBER_FOR_REG_NUMBER:
                parkingService.getSlotNoFromRegistrationNo(inputs[1]);
                break;
            default:
                break;
        }
    }
}