package org.sanmarcux.polleria.identity.dto;

import org.sanmarcux.polleria.identity.model.RoleName;

/** Both values are null when nobody is signed in. */
public record CurrentSession(RoleName role, String email) {
}
