import { api } from '../api/api-client.js';
import { requireRole } from '../auth/auth.js';
import { el } from '../dom.js';
import { dateTime, money } from '../format.js';
import { showLayout } from '../layout.js';

const STATUS = { RECEIVED: 'Recibido' };

showLayout();

const content = document.getElementById('orders');
const placedNow = Number(new URLSearchParams(location.search).get('nuevo'));
try {
    await requireRole('CUSTOMER');
    const orders = await api.get('/api/orders');
    if (orders.some(order => order.id === placedNow)) {
        document.getElementById('confirmation').hidden = false;
    }
    content.replaceChildren(...orders.length
        ? orders.map(orderRow)
        : [el('p', {}, 'Todavía no tienes pedidos. ', el('a', { href: '/#carta' }, 'Elige algo de la carta'), '.')]);
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudieron cargar tus pedidos. Actualiza la página para intentarlo de nuevo.';
}

/** The items are loaded the first time that it opens. */
function orderRow(order) {
    const items = el('div', { className: 'order-items' }, 'Cargando…');
    const row = el('details', { className: 'order' },
        el('summary', {},
            el('span', { className: 'order-number' }, `Pedido ${order.id}`),
            el('span', {}, dateTime(order.createdAt)),
            el('span', { className: 'order-status' }, STATUS[order.status]),
            el('span', { className: 'price' }, money(order.totalAmount))),
        items);
    row.addEventListener('toggle', () => showItems(order.id, items), { once: true });
    row.open = order.id === placedNow;
    return row;
}

async function showItems(orderId, container) {
    try {
        const order = await api.get(`/api/orders/${orderId}`);
        container.replaceChildren(el('ul', { className: 'price-list' }, ...order.items.map(item =>
            el('li', { className: 'price-row' },
                el('span', {}, `${item.quantity} × ${item.itemName}, ${item.variantName}`,
                    el('small', {}, `${money(item.unitPrice)} cada uno`)),
                el('span', { className: 'price' }, money(item.subtotal))))));
    } catch (error) {
        container.textContent = error.message;
    }
}
