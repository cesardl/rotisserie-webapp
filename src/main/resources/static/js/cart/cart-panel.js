import { api } from '../api/api-client.js';
import { session } from '../auth/auth.js';
import { el } from '../dom.js';
import { money } from '../format.js';
import { cart } from './cart.js';
import { quantityField } from './quantity.js';

const panel = document.getElementById('cart');
const openButton = document.getElementById('cart-open');
const list = document.getElementById('cart-lines');
const total = document.getElementById('cart-total');
const notice = document.getElementById('cart-notice');
const sendButton = document.getElementById('cart-send');

/** The products on the menu by variant id, as { name, variantName, price }. */
let products = new Map();

/** "reloadMenu" gets the current menu, and also shows it on the page. */
export function startCart(menu, reloadMenu) {
    useMenu(menu);
    cart.onChange(show);
    sendButton.addEventListener('click', () => send(reloadMenu));
    if (location.hash === '#pedido') {
        window.bootstrap.Offcanvas.getOrCreateInstance(panel).show();
    }
    session.then(({ role }) => {
        sendButton.textContent = role ? 'Enviar pedido' : 'Ingresar para pedir';
    }).catch(() => {
        // The header already says that the session could not be checked, and send() checks it again.
    });
}

/** Takes the names and prices from the menu, and drops the lines that are no longer on it. */
function useMenu(menu) {
    products = new Map(menu.flatMap(category => category.items).flatMap(item => item.variants.map(variant =>
        [variant.id, { name: item.name, variantName: variant.name, price: variant.price }])));
    cart.lines().filter(line => !products.has(line.variantId)).forEach(line => cart.set(line.variantId, 0));
    show();
}

function show() {
    const lines = cart.lines().filter(line => products.has(line.variantId));
    const units = lines.reduce((sum, line) => sum + line.quantity, 0);
    list.replaceChildren(...lines.map(cartLine));
    total.textContent = money(totalOf(lines));
    document.getElementById('cart-empty').hidden = units > 0;
    document.getElementById('cart-footer').hidden = units === 0;
    openButton.hidden = units === 0;
    openButton.textContent = `Ver pedido (${units}) ${money(totalOf(lines))}`;
    document.getElementById('cart-status').textContent = `Productos en tu pedido: ${units}`;
}

/** In cents, because sums of decimals are not exact. This is only a preview: the server calculates the real total. */
function totalOf(lines) {
    return lines.reduce((sum, line) => sum + Math.round(products.get(line.variantId).price * 100) * line.quantity, 0) / 100;
}

function cartLine({ variantId, quantity }) {
    const { name, variantName, price } = products.get(variantId);
    const label = `${name}, ${variantName}`;
    return el('li', { className: 'cart-line' },
        el('div', {}, el('strong', {}, name), el('span', { className: 'd-block' }, variantName)),
        el('span', { className: 'price' }, money(totalOf([{ variantId, quantity }]))),
        quantityField({ label, value: quantity, onChange: value => cart.set(variantId, value) }),
        el('button', {
            type: 'button', className: 'btn btn-link link-danger p-0', 'aria-label': `Quitar ${label}`,
            onclick: () => cart.set(variantId, 0),
        }, 'Quitar'));
}

async function send(reloadMenu) {
    notice.textContent = '';
    sendButton.disabled = true;
    try {
        const { role } = await api.get('/api/auth/session');
        if (!role) {
            location.assign('/login.html');
            return;
        }
        if (role !== 'CUSTOMER') {
            notice.textContent = 'Para pedir, ingresa con una cuenta de cliente.';
            return;
        }
        // The page may have been open for hours, and nobody should pay a price that they did not see.
        const seen = total.textContent;
        useMenu(await reloadMenu());
        if (total.textContent !== seen) {
            notice.textContent = 'La carta cambió. Revisa tu pedido antes de enviarlo.';
            return;
        }
        const order = await api.post('/api/orders', { items: cart.lines() });
        cart.clear();
        location.assign(`/orders.html?nuevo=${order.id}`);
    } catch (error) {
        if (error.status === 401) {
            location.assign('/login.html');
        }
        notice.textContent = error.status ? error.message : 'No se pudo enviar el pedido. Revisa tu conexión.';
    } finally {
        sendButton.disabled = false;
    }
}
