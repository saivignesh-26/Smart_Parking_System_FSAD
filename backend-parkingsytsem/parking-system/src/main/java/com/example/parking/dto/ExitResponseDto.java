package com.example.parking.dto;

public class ExitResponseDto {

    private Long bookingId;
    private String passengerName;
    private String slotNumber;
    private long roundedUpHours;
    private double amountDue;
    private boolean paymentRequired;
    private String message;

    public ExitResponseDto() {
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public long getRoundedUpHours() {
        return roundedUpHours;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public boolean isPaymentRequired() {
        return paymentRequired;
    }

    public String getMessage() {
        return message;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setRoundedUpHours(long roundedUpHours) {
        this.roundedUpHours = roundedUpHours;
    }

    public void setAmountDue(double amountDue) {
        this.amountDue = amountDue;
    }

    public void setPaymentRequired(boolean paymentRequired) {
        this.paymentRequired = paymentRequired;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}