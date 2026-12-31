import { api } from '../api/api-client.js';
import { requireRole } from '../auth/auth.js';
import { el } from '../dom.js';
import { dateTime, money } from '../format.js';
import { showLayout } from '../layout.js';
import { isFinal, orderItems, orderStatus, statusButtons } from './order-view.js';

showLayout();

const content = document.getElementById('orders');
const confirmation = document.getElementById('confirmation');
const placedNow = Number(new URLSearchParams(location.search).get('nuevo'));
try {
    await requireRole('CUSTOMER');
    const orders = await api.get('/api/orders');
    confirmation.hidden = !orders.some(order => order.id === placedNow && order.status === 'RECEIVED');
    content.replaceChildren(...orders.length
        ? orders.map(order => orderRow(order, order.id === placedNow))
        : [el('p', {}, 'Todavía no tienes pedidos. ', el('a', { href: '/#carta' }, 'Elige algo de la carta'), '.')]);
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudieron cargar tus pedidos. Actualiza la página para intentarlo de nuevo.';
}

function orderRow(order, open) {
    const row = el('details', { className: 'order', open },
        el('summary', {},
            el('span', { className: 'order-number' }, `Pedido ${order.id}`),
            el('span', {}, dateTime(order.createdAt)),
            orderStatus(order),
            el('span', { className: 'price' }, money(order.totalAmount))),
        el('div', { className: 'order-items' },
            orderItems(order),
            isFinal(order) ? null : statusButtons(order, { REJECTED: 'Rechazar pedido' },
                () => api.post(`/api/orders/${order.id}/rejection`),
                changed => {
                    row.replaceWith(orderRow(changed, true));
                    confirmation.hidden = true;
                })));
    return row;
}
