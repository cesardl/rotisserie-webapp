import { api } from './api/api-client.js';
import { profile, session } from './auth/auth.js';
import { cart } from './cart/cart.js';
import { el } from './dom.js';

const LINKS = {
    ADMIN: [
        ['/admin/dashboard.html', 'Panel'], ['/admin/orders.html', 'Pedidos'],
        ['/admin/products.html', 'Productos'], ['/admin/categories.html', 'Categorías']],
    CUSTOMER: [['/orders.html', 'Mis pedidos'], ['/profile.html', 'Mis datos']],
    ANONYMOUS: [['/login.html', 'Ingresar'], ['/register.html', 'Crear cuenta']],
};

/** Fills the header and the footer that every page shares. */
export function showLayout() {
    const nav = el('nav', {
        // On a phone, the five links of the administrator only fit in one line with the smaller gap.
        className: 'd-flex flex-wrap align-items-center column-gap-2 column-gap-md-3', 'aria-label': 'Principal',
    });
    document.getElementById('site-header').append(el('div', { className: 'container' },
        el('a', { className: 'brand', href: '/' }, 'La Pollería'), nav));
    document.getElementById('site-footer').append(el('div', { className: 'container' },
        'Precios en soles. Imágenes referenciales.'));

    // Administrators have no name, and the email is enough if the name of a customer cannot be loaded.
    const firstName = profile.then(customer => customer?.firstName).catch(() => null);
    session.then(async ({ role, email }) => {
        showLinks(nav, role);
        if (role) {
            const greeting = el('p', { className: 'greeting' });
            nav.before(greeting);
            greeting.textContent = `Hola, ${(await firstName) ?? email}`;
        }
    }).catch(error => {
        console.error(error);
        nav.append('No se pudo comprobar tu sesión. Actualiza la página.');
    });
}

function showLinks(nav, role) {
    nav.append(...LINKS[role ?? 'ANONYMOUS'].map(([href, text]) => link(href, text)));
    if (role) {
        nav.append(el('button', { type: 'button', className: 'btn btn-link nav-link', onclick: leave }, 'Salir'));
    }
}

function link(href, text) {
    const anchor = el('a', { className: 'nav-link', href }, text);
    if (location.pathname === href) {
        anchor.setAttribute('aria-current', 'page');
    }
    return anchor;
}

async function leave() {
    await api.postForm('/api/auth/logout', {});
    cart.clear();
    location.assign('/');
}
