import { el } from '../dom.js';
import { money } from '../format.js';

/** In the order of the life of an order. The colors can be told apart with color blindness. */
export const STATUSES = {
    RECEIVED: { name: 'Recibido', color: '#e0a400' },
    PROCESSING: { name: 'En preparación', color: '#2b7bbb' },
    DELIVERED: { name: 'Entregado', color: '#7a3b69' },
    PAID: { name: 'Pagado', color: '#1f6b3a' },
    REJECTED: { name: 'Rechazado', color: '#8f8a83' },
};

/** What cannot be undone, as the start of its question. */
const FINAL = { PAID: '¿Marcar como pagado', REJECTED: '¿Rechazar' };

export const isFinal = order => order.status in FINAL;

export function orderStatus(order) {
    const { name, color } = STATUSES[order.status];
    return el('span', { className: 'order-status', style: `--status: ${color}` }, name);
}

/**
 * Buttons that change an order. "changes" has the text of each one by status, "send" asks the server for the
 * change, and "show" draws the order that it answers. The page needs an element "status" to announce it.
 */
export function statusButtons(order, changes, send, show) {
    const problem = el('p', { role: 'alert', className: 'text-danger mb-0' });
    // Only one change at a time: the answer of a second one would arrive after the order was drawn again.
    const disable = disabled => buttons.forEach(button => { button.disabled = disabled; });
    const change = async status => {
        if (status in FINAL && !confirm(`${FINAL[status]} el pedido ${order.id}? No se puede deshacer.`)) {
            return;
        }
        disable(true);
        problem.textContent = '';
        try {
            const changed = await send(status);
            show(changed);
            document.getElementById('status').textContent = `Pedido ${order.id}: ${STATUSES[changed.status].name}`;
        } catch (error) {
            console.error(error);
            problem.textContent = error.status
                ? error.message
                : 'No se pudo conectar con el servidor. Inténtalo de nuevo.';
            disable(false);
        }
    };
    const buttons = Object.entries(changes).map(([status, text]) => el('button', {
        type: 'button', className: `btn ${status === 'REJECTED' ? 'btn-outline-secondary' : 'btn-primary'}`,
        'aria-label': `${text}, pedido ${order.id}`, onclick: () => change(status),
    }, text));
    return el('div', { className: 'd-flex flex-wrap align-items-center gap-2 mt-3' }, ...buttons, problem);
}

/** What was ordered, with the prices of that moment. */
export function orderItems(order) {
    return el('ul', { className: 'price-list' }, ...order.items.map(item =>
        el('li', { className: 'price-row' },
            el('span', {}, `${item.quantity} × ${item.itemName}, ${item.variantName}`,
                el('small', {}, `${money(item.unitPrice)} cada uno`)),
            el('span', { className: 'price' }, money(item.subtotal)))));
}
