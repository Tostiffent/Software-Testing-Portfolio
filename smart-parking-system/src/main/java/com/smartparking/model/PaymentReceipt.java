package com.smartparking.model;

/** Proof of payment for a ticket (R13). */
public final class PaymentReceipt {

    private final String ticketId;
    private final int fee;
    private final int amountTendered;
    private final int change;
    private final PaymentMethod method;

    public PaymentReceipt(String ticketId, int fee, int amountTendered, int change, PaymentMethod method) {
        this.ticketId = ticketId;
        this.fee = fee;
        this.amountTendered = amountTendered;
        this.change = change;
        this.method = method;
    }

    public String getTicketId() {
        return ticketId;
    }

    public int getFee() {
        return fee;
    }

    public int getAmountTendered() {
        return amountTendered;
    }

    public int getChange() {
        return change;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    @Override
    public String toString() {
        return "Receipt for " + ticketId + " | fee Rs." + fee + " | paid Rs." + amountTendered
                + " via " + method + " | change Rs." + change;
    }
}
