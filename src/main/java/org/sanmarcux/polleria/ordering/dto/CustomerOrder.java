package org.sanmarcux.polleria.ordering.dto;

import org.sanmarcux.polleria.customer.dto.CustomerContact;

/** An order and who placed it. */
public record CustomerOrder(OrderDetails order, CustomerContact customer) {
}
