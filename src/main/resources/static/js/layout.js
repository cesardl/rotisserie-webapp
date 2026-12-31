import { logOut, session } from './auth/auth.js';
import { cart } from './cart/cart.js';
import { el } from './dom.js';

const LINKS = {
    ADMIN: [['/admin/products.html', 'Productos'], ['/admin/categories.html', 'Categorías']],
    CUSTOMER: [['/orders.html', 'Mis pedidos']],
    ANONYMOUS: [['/login.html', 'Ingresar'], ['/register.html', 'Crear cuenta']],
};

/** Fills the header and the footer that every page shares. */
export function showLayout() {
    const nav = el('nav', { className: 'd-flex align-items-center gap-3', 'aria-label': 'Principal' });
    document.getElementById('site-header').append(el('div', { className: 'container' },
        el('a', { className: 'brand', href: '/' }, 'La Pollería'), nav));
    document.getElementById('site-footer').append(el('div', { className: 'container' },
        'Precios en soles. Imágenes referenciales.'));

    session.then(({ role }) => showLinks(nav, role)).catch(error => {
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
    await logOut();
    cart.clear();
    location.assign('/');
}
