package org.sanmarcux.polleria.customer.dto;

/** What the customer registered, except the password. */
public record CustomerProfile(long id, String firstName, String lastName, String phoneNumber, String email) {
}
