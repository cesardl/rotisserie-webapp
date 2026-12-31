import { el } from '../dom.js';
import { money } from '../format.js';

const STATUS = { RECEIVED: 'Recibido' };

export const orderStatus = order => el('span', { className: 'order-status' }, STATUS[order.status]);

/** What was ordered, with the prices of that moment. */
export function orderItems(order) {
    return el('ul', { className: 'price-list' }, ...order.items.map(item =>
        el('li', { className: 'price-row' },
            el('span', {}, `${item.quantity} × ${item.itemName}, ${item.variantName}`,
                el('small', {}, `${money(item.unitPrice)} cada uno`)),
            el('span', { className: 'price' }, money(item.subtotal)))));
}
