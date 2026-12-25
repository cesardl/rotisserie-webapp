package org.sanmarcux.polleria.identity.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Creates the administrator on the first start, from POLLERIA_ADMIN_EMAIL and POLLERIA_ADMIN_PASSWORD.
 * Once it exists the variables have no effect, so they can be removed and never reset a password.
 */
@Component
class AdministratorProvisioner implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdministratorProvisioner.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AccountService accounts;
    private final String email;
    private final String password;

    AdministratorProvisioner(AccountService accounts, @Value("${POLLERIA_ADMIN_EMAIL:}") String email,
            @Value("${POLLERIA_ADMIN_PASSWORD:}") String password) {
        this.accounts = accounts;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (accounts.administratorExists()) {
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            LOG.warn("There is no administrator: set POLLERIA_ADMIN_EMAIL and POLLERIA_ADMIN_PASSWORD and restart");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "POLLERIA_ADMIN_PASSWORD needs at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        accounts.createAdministrator(email, password);
        LOG.info("Administrator created");
    }
}
