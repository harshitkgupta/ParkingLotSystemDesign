package com.gojek.model;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

public abstract class Vehicle implements Externalizable {
    private String number;
    private String color;

    public Vehicle(String number, String color) {
        this.number = number;
        this.color = color;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }
    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeObject(getNumber());
        out.writeObject(getColor());
    }


    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        setNumber((String) in.readObject());
        setColor((String) in.readObject());
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "number='" + number + '\'' +
                ", color='" + color + '\'' +
                '}';
    }


}
