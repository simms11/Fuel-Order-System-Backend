package com.aviation.fuel_order_system.exception;

public class InvalidStatusTransitionException extends RuntimeException{

    public InvalidStatusTransitionException(String message){
        super(message);
    }
}
