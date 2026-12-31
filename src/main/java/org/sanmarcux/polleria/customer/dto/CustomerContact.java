package org.sanmarcux.polleria.customer.dto;

/** Whom to ask for, and where to call. The phone number is null if the customer gave none. */
public record CustomerContact(String firstName, String lastName, String phoneNumber) {
}
