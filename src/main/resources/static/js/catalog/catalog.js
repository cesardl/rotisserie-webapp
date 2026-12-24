import { api } from '../api/api-client.js';
import { quantityField } from '../cart/quantity.js';
import { el } from '../dom.js';
import { money } from '../format.js';

const PLACEHOLDER = '/img/placeholder.svg';

/** Returns the active categories, each with its items. Categories without items are left out. */
export async function loadMenu() {
    const [categories, items] = await Promise.all([api.get('/api/catalog/categories'), api.get('/api/catalog/items')]);
    return categories
        .map(category => ({ ...category, items: items.filter(item => item.categoryId === category.id) }))
        .filter(category => category.items.length > 0);
}

/** "onAdd" receives a variant id and a quantity. */
export function showMenu(menu, nav, content, onAdd) {
    nav.replaceChildren(...menu.map(category => el('a', { href: `#categoria-${category.id}` }, category.name)));
    content.replaceChildren(...menu.map(category => categorySection(category, onAdd)));
}

function categorySection(category, onAdd) {
    return el('section', { id: `categoria-${category.id}`, className: 'menu-category' },
        el('h2', {}, category.name),
        category.description && el('p', { className: 'lead' }, category.description),
        el('div', { className: 'row row-cols-1 row-cols-md-2 row-cols-xl-3 g-4 pt-2' },
            ...category.items.map(item => el('div', { className: 'col' }, dish(item, onAdd)))));
}

function dish(item, onAdd) {
    const image = el('img', { className: 'card-img-top', src: item.imageUrl ?? PLACEHOLDER, alt: '', loading: 'lazy' });
    image.addEventListener('error', () => { image.src = PLACEHOLDER; }, { once: true });
    return el('article', { className: 'card dish' },
        image,
        el('div', { className: 'card-body' },
            el('h3', {}, item.name),
            item.description && el('p', { className: 'description' }, item.description),
            orderForm(item, onAdd)));
}

function orderForm(item, onAdd) {
    const button = el('button', { type: 'submit', className: 'btn btn-primary flex-fill' }, 'Agregar');
    const form = el('form', { className: 'order-form' },
        el('fieldset', { className: 'price-list' },
            el('legend', { className: 'visually-hidden' }, `Opciones de ${item.name}`),
            ...item.variants.map((variant, index) => priceRow(variant, index === 0))),
        el('div', { className: 'd-flex gap-2 pt-3' }, quantityField({ label: `Cantidad de ${item.name}` }), button));
    form.addEventListener('submit', event => {
        event.preventDefault();
        onAdd(Number(form.elements.variant.value), Number(form.elements.quantity.value));
        button.textContent = 'Agregado';
        setTimeout(() => { button.textContent = 'Agregar'; }, 1500);
    });
    return form;
}

function priceRow(variant, checked) {
    return el('label', { className: 'price-row' },
        el('input', { type: 'radio', className: 'form-check-input', name: 'variant', value: variant.id, checked }),
        el('span', {}, variant.name, variant.description && el('small', {}, variant.description)),
        el('span', { className: 'price' }, money(variant.price)));
}
