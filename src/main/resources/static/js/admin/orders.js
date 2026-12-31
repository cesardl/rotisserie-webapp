import { api } from '../api/api-client.js';
import { requireRole } from '../auth/auth.js';
import { el } from '../dom.js';
import { dateTime, money } from '../format.js';
import { showLayout } from '../layout.js';
import { orderItems, orderStatus } from '../orders/order-view.js';

showLayout();

const content = document.getElementById('orders');
try {
    await requireRole('ADMIN');
    const orders = await api.get('/api/admin/orders');
    content.replaceChildren(...orders.length ? orders.map(orderRow) : [el('p', {}, 'Todavía no hay pedidos.')]);
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudieron cargar los pedidos. Actualiza la página para intentarlo de nuevo.';
}

function orderRow({ order, customer }) {
    return el('article', { className: 'order py-4' }, el('div', { className: 'row' },
        el('div', { className: 'col-md-4' },
            el('h2', { className: 'order-number' }, `Pedido ${order.id}`),
            el('p', {}, dateTime(order.createdAt), el('br'), orderStatus(order)),
            el('p', { className: 'text-break' },
                el('strong', {}, `${customer.firstName} ${customer.lastName}`), el('br'),
                customer.phoneNumber ?? 'Sin teléfono')),
        el('div', { className: 'col-md-8' },
            orderItems(order),
            el('p', { className: 'price-row fs-5 mb-0' },
                'Total', el('span', { className: 'price' }, money(order.totalAmount))))));
}
