package com.mds.scc;

public class Car {
    //define main car components
    String name, price, seats, transmission;
    int carImage, daytotalprice;
    //constrcuter to create car object and all its details
    public Car(String name, String price, String seats, String transmission, int daytotalprice, int carImage) {
        this.name = name;
        this.price = price;
        this.seats = seats;
        this.transmission = transmission;
        this.carImage = carImage;
        this.daytotalprice = daytotalprice;
    }
//allows carAdapter to get the car details
    public String getName() {
        return name;
    }public String getPrice() {
        return price;
    }public String getSeats() {
        return seats;
    }public String getTransmission() {
        return transmission;
    }public int getDaytotalprice() {
        return daytotalprice;
    }public int getCarImage() {
        return carImage;
    }
}