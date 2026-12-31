package org.sanmarcux.polleria.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.sanmarcux.polleria.shared.validation.Password;

/** Lengths match the database. */
public record CustomerRegistration(
        @NotBlank @Size(max = 60) String firstName,
        @NotBlank @Size(max = 60) String lastName,
        @Pattern(regexp = "\\+?[0-9 ]{6,19}", message = "debe ser un número de teléfono") String phoneNumber,
        @NotBlank @Email @Size(max = 254) String email,
        @Password String password) {

    /** Leaves the password out, in case a registration is ever logged. */
    @Override
    public String toString() {
        return "CustomerRegistration[email=" + email + "]";
    }
}
