package org.sanmarcux.polleria.catalog.dto;

/** A category as the administrator sees it. */
public record CategoryDetails(long id, String name, String description, int displayOrder, boolean active) {
}
