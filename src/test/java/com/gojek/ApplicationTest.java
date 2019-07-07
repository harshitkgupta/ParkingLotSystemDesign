package com.gojek;

import com.gojek.exception.ErrorCode;
import com.gojek.exception.ParkingException;
import com.gojek.model.Car;
import com.gojek.service.ParkingService;
import com.gojek.service.ParkingServiceImpl;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import static org.hamcrest.CoreMatchers.is;

import org.junit.rules.ExpectedException;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertTrue;

public class ApplicationTest
{
    					;
    private final ByteArrayOutputStream outContent	= new ByteArrayOutputStream();

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void init()
    {
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void cleanUp()
    {
        System.setOut(null);
    }

    @Test
    public void createParkingLot() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        instance.createParkingLot( 65);
        assertTrue("Created a parking lot with 65 slots".equalsIgnoreCase(outContent.toString().trim()));
        instance.doCleanup();
    }

    @Test
    public void alreadyExistParkingLot() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        instance.createParkingLot(65);
        assertTrue("Created a parking lot with 65 slots".equalsIgnoreCase(outContent.toString().trim()));
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_ALREADY_EXIST.getMessage()));
        instance.createParkingLot(65);
        instance.doCleanup();
    }

    @Test
    public void testParkingCapacity() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 11);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.park( new Car("KA-01-BB-0001", "Black"));
        assertEquals(3, instance.getAvailableSlotsCount());
        instance.doCleanup();
    }

    @Test
    public void testEmptyParkingLot() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.getStatus();
        assertTrue("Sorry,CarParkingDoesnotExist".equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.createParkingLot( 6);
        instance.getStatus();
        assertTrue(
                "Sorry,CarParkingDoesnotExist\ncreatedparkinglotwith6slots\nSlotNo.\tRegistrationNo.\tColor\nSorry,parkinglotisempty."
                        .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void testParkingLotIsFull() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 2);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.park( new Car("KA-01-BB-0001", "Black"));
        assertTrue("createdparkinglotwith2slots\\nAllocatedslotnumber:1\nAllocatedslotnumber:2\nSorry,parkinglotisfull"
                .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void testNearestSlotAllotment() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 5);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.getSlotNoFromRegistrationNo( "KA-01-HH-1234");
        instance.getSlotNoFromRegistrationNo( "KA-01-HH-9999");
        assertTrue("createdparkinglotwith5slots\nAllocatedslotnumber:1\nAllocatedslotnumber:2"
                .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void leave() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.unPark( 2);
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 6);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.park( new Car("KA-01-BB-0001", "Black"));
        instance.unPark( 4);
        assertTrue(
                "Sorry,CarParkingDoesnotExist\ncreatedparkinglotwith6slots\nAllocatedslotnumber:1\nAllocatedslotnumber:2\nAllocatedslotnumber:3\nSlotnumber4isfree"
                        .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void testWhenVehicleAlreadyPresent() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 3);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertTrue(
                "Sorry,CarParkingDoesnotExist\ncreatedparkinglotwith3slots\nAllocatedslotnumber:1\nSorry,vehicleisalreadyparked."
                        .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void testWhenVehicleAlreadyPicked() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.park( new Car("KA-01-HH-1234", "White"));
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 99);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.unPark( 1);
        instance.unPark( 1);
        assertTrue(
                "Sorry,CarParkingDoesnotExist\ncreatedparkinglotwith99slots\nAllocatedslotnumber:1\nAllocatedslotnumber:2\nSlotnumberisEmptyAlready."
                        .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();
    }

    @Test
    public void testStatus() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.getStatus();
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 8);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.getStatus();
        assertTrue(
                "Sorry,CarParkingDoesnotExist\ncreatedparkinglotwith8slots\nAllocatedslotnumber:1\nAllocatedslotnumber:2\nSlotNo.\tRegistrationNo.\tColor\n1\tKA-01-HH-1234\tWhite\n2\tKA-01-HH-9999\tWhite"
                        .equalsIgnoreCase(outContent.toString().trim().replace(" ", "")));
        instance.doCleanup();

    }

    @Test
    public void testGetSlotsByRegNo() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.getSlotNoFromRegistrationNo( "KA-01-HH-1234");
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 10);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.getSlotNoFromRegistrationNo( "KA-01-HH-1234");
        assertEquals("Sorry,CarParkingDoesnotExist\n" + "Createdparkinglotwith6slots\n" + "\n"
                        + "Allocatedslotnumber:1\n" + "\n" + "Allocatedslotnumber:2\n1",
                outContent.toString().trim().replace(" ", ""));
        instance.getSlotNoFromRegistrationNo( "KA-01-HH-1235");
        assertEquals("Sorry,CarParkingDoesnotExist\n" + "Createdparkinglotwith10slots\n" + "\n"
                        + "Allocatedslotnumber:1\n" + "\n" + "Allocatedslotnumber:2\n1\nNotFound",
                outContent.toString().trim().replace(" ", ""));
        instance.doCleanup();
    }

    @Test
    public void testGetSlotsByColor() throws Exception
    {
        ParkingService instance = new ParkingServiceImpl();
        thrown.expect(ParkingException.class);
        thrown.expectMessage(is(ErrorCode.PARKING_NOT_EXIST_ERROR.getMessage()));
        instance.getRegNumberForColor( "white");
        assertEquals("Sorry,CarParkingDoesnotExist", outContent.toString().trim().replace(" ", ""));
        instance.createParkingLot( 7);
        instance.park( new Car("KA-01-HH-1234", "White"));
        instance.park( new Car("KA-01-HH-9999", "White"));
        instance.getStatus();
        instance.getRegNumberForColor( "Cyan");
        assertEquals(
                "Sorry,CarParkingDoesnotExist\n" + "Createdparkinglotwith7slots\n" + "\n" + "Allocatedslotnumber:1\n"
                        + "\n" + "Allocatedslotnumber:2\nKA-01-HH-1234,KA-01-HH-9999",
                outContent.toString().trim().replace(" ", ""));
        instance.getRegNumberForColor( "Red");
        assertEquals(
                "Sorry,CarParkingDoesnotExist\n" + "Createdparkinglotwith6slots\n" + "\n" + "Allocatedslotnumber:1\n"
                        + "\n" + "Allocatedslotnumber:2\n" + "KA-01-HH-1234,KA-01-HH-9999,Notfound",
                outContent.toString().trim().replace(" ", ""));
        instance.doCleanup();

    }
}
