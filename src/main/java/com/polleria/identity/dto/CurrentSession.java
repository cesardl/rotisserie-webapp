package com.polleria.identity.dto;

import com.polleria.identity.model.RoleName;

/** Both values are null when nobody is signed in. */
public record CurrentSession(RoleName role, String email) {
}
