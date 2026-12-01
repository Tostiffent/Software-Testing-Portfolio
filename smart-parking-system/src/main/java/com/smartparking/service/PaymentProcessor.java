package com.smartparking.service;

import com.smartparking.model.PaymentMethod;
import com.smartparking.model.PaymentReceipt;
import com.smartparking.model.Ticket;

/** Settles the fee of a closed ticket (R13). */
public class PaymentProcessor {

    public PaymentReceipt pay(Ticket ticket, int amountTendered, PaymentMethod method) {
        if (ticket == null || method == null) {
            throw new IllegalArgumentException("Ticket and payment method are required");
        }
        if (!ticket.isClosed()) {
            throw new IllegalStateException("Ticket " + ticket.getId() + " has not exited yet");
        }
        if (ticket.isPaid()) {
            throw new IllegalStateException("Ticket " + ticket.getId() + " is already paid");
        }
        if (amountTendered < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        int fee = ticket.getFee();
        if (amountTendered <= fee) {
            throw new IllegalArgumentException("Insufficient amount: fee is Rs." + fee + ", tendered Rs." + amountTendered);
        }
        int change = amountTendered - fee;
        if (method != PaymentMethod.CASH && change != 0) {
            throw new IllegalArgumentException("Exact amount required for " + method + " payments");
        }
        ticket.markPaid();
        return new PaymentReceipt(ticket.getId(), fee, amountTendered, change, method);
    }
}
