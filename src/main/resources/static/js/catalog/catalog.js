import { api } from '../api/api-client.js';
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

export function showMenu(menu, nav, content) {
    nav.replaceChildren(...menu.map(category => el('a', { href: `#categoria-${category.id}` }, category.name)));
    content.replaceChildren(...menu.map(categorySection));
}

function categorySection(category) {
    return el('section', { id: `categoria-${category.id}`, className: 'menu-category' },
        el('h2', {}, category.name),
        category.description && el('p', { className: 'lead' }, category.description),
        el('div', { className: 'row row-cols-1 row-cols-md-2 row-cols-xl-3 g-4 pt-2' },
            ...category.items.map(item => el('div', { className: 'col' }, dish(item)))));
}

function dish(item) {
    const image = el('img', { className: 'card-img-top', src: item.imageUrl ?? PLACEHOLDER, alt: '', loading: 'lazy' });
    image.addEventListener('error', () => { image.src = PLACEHOLDER; }, { once: true });
    return el('article', { className: 'card dish' },
        image,
        el('div', { className: 'card-body' },
            el('h3', {}, item.name),
            item.description && el('p', { className: 'description' }, item.description),
            el('ul', { className: 'price-list' }, ...item.variants.map(priceRow))));
}

function priceRow(variant) {
    return el('li', { className: 'price-row' },
        el('span', {}, variant.name, variant.description && el('small', {}, variant.description)),
        el('span', { className: 'price' }, money(variant.price)));
}
