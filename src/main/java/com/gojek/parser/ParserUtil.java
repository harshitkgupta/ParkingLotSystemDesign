package com.gojek.parser;

import com.gojek.constants.Constant;

import java.util.HashMap;
import java.util.Map;

public class ParserUtil {
    private static volatile Map<String, Integer> commandsParamCountMap = new HashMap<String, Integer>();

    static
    {
        commandsParamCountMap.put(Constant.CREATE_PARKING_LOT, 1);
        commandsParamCountMap.put(Constant.PARK, 2);
        commandsParamCountMap.put(Constant.LEAVE, 1);
        commandsParamCountMap.put(Constant.STATUS, 0);
        commandsParamCountMap.put(Constant.REG_NUMBER_FOR_CARS_WITH_COLOR, 1);
        commandsParamCountMap.put(Constant.SLOTS_NUMBER_FOR_CARS_WITH_COLOR, 1);
        commandsParamCountMap.put(Constant.SLOTS_NUMBER_FOR_REG_NUMBER, 1);
    }

    public static boolean validate(String inputString)
    {
        // Split the input string to validate command and input value
        boolean valid = true;
        try
        {
            String[] inputs = inputString.split(" ");
            int paramsCount = commandsParamCountMap.get(inputs[0]);

            switch (inputs.length)
            {
                case 1:
                    if (paramsCount != 0) // e.g status -> inputs = 1
                        valid = false;
                    break;
                case 2:
                    if (paramsCount != 1) // create_parking_lot 6 -> inputs = 2
                        valid = false;
                    break;
                case 3:
                    if (paramsCount != 2) // park KA-01-P-333 White -> inputs = 3
                        valid = false;
                    break;
                default:
                    valid = false;
            }
        }
        catch (Exception e)
        {
            valid = false;
        }
        return valid;
    }
}
