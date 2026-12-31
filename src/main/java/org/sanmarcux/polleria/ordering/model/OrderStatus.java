package org.sanmarcux.polleria.ordering.model;

/** The life of an order: one step at a time, never back. Paid and rejected orders do not change again. */
public enum OrderStatus {
    RECEIVED, PROCESSING, DELIVERED, PAID, REJECTED;

    public boolean canBecome(OrderStatus next) {
        return switch (this) {
            case RECEIVED -> next == PROCESSING || next == REJECTED;
            case PROCESSING -> next == DELIVERED || next == REJECTED;
            case DELIVERED -> next == PAID || next == REJECTED;
            case PAID, REJECTED -> false;
        };
    }
}
