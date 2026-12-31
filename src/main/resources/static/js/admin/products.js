import { api } from '../api/api-client.js';
import { el } from '../dom.js';
import { money } from '../format.js';
import { actions, byOrder, hiddenMark, save, startAdminPage, visible } from './catalog-page.js';
import { openForm } from './form-dialog.js';

const VARIANT_FIELDS = [
    { name: 'name', label: 'Nombre', help: 'Lo que elige el cliente: «Medio pollo», «Familiar», «1 litro».' },
    { name: 'description', label: 'Descripción (opcional)' },
    { name: 'price', label: 'Precio en soles', type: 'number', attributes: { min: 0.01, step: 0.01, inputMode: 'decimal' } },
    visible,
];

let categories = [];
let items = [];

document.getElementById('create').addEventListener('click', () => openForm({
    title: 'Nuevo producto',
    fields: itemFields(),
    values: { categoryId: categories[0]?.id, displayOrder: 1, active: true },
    save: values => saveItem('post', '/items', values),
}));

await startAdminPage(render);

async function render() {
    [categories, items] = await Promise.all([
        api.get('/api/admin/catalog/categories'), api.get('/api/admin/catalog/items')]);
    document.getElementById('create').disabled = categories.length === 0;
    document.getElementById('products').replaceChildren(...categories.length
        ? categories.map(section)
        : [el('p', {}, 'Primero ', el('a', { href: '/admin/categories.html' }, 'crea una categoría'), '.')]);
}

function section(category) {
    const own = items.filter(item => item.categoryId === category.id);
    return el('section', { className: 'mb-5' },
        el('h2', {}, category.name, ' ', hiddenMark(category)),
        own.length
            ? el('ul', { className: 'list-unstyled' }, ...own.map(product))
            : el('p', { className: 'text-secondary' }, 'Sin productos todavía.'));
}

function product(item) {
    const path = `/items/${item.id}`;
    return el('li', { className: 'admin-product' },
        el('img', { src: item.imageUrl ?? '/img/placeholder.svg', alt: '', loading: 'lazy' }),
        el('div', {},
            el('div', { className: 'admin-row' },
                el('div', { className: 'flex-fill' },
                    el('h3', { className: 'd-inline fs-5' }, item.name), ' ', hiddenMark(item),
                    item.description && el('div', { className: 'text-secondary' }, item.description)),
                actions({
                    item, path, name: item.name, render,
                    edit: () => openForm({
                        title: 'Editar producto', fields: itemFields(), values: item,
                        save: values => saveItem('put', path, values),
                    }),
                })),
            item.variants.some(variant => variant.active) ? null
                : el('p', { className: 'my-2' }, 'Agrega una opción con precio para que aparezca en la carta.'),
            el('ul', { className: 'list-unstyled mb-2' }, ...item.variants.map(variant => variantRow(item, variant))),
            el('button', {
                type: 'button', className: 'btn btn-link p-0', 'aria-label': `Agregar opción a ${item.name}`,
                onclick: () => openForm({
                    title: `Nueva opción de ${item.name}`, fields: VARIANT_FIELDS, values: { active: true },
                    save: values => save('post', `${path}/variants`, values, render),
                }),
            }, 'Agregar opción')));
}

function variantRow(item, variant) {
    const path = `/variants/${variant.id}`;
    return el('li', { className: 'admin-row' },
        el('div', { className: 'flex-fill' }, variant.name, ' ', hiddenMark(variant)),
        el('span', { className: 'price' }, money(variant.price)),
        actions({
            item: variant, path, name: `${item.name}, ${variant.name}`, render,
            edit: () => openForm({
                title: `Editar opción de ${item.name}`, fields: VARIANT_FIELDS, values: variant,
                save: values => save('put', path, values, render),
            }),
        }));
}

function itemFields() {
    return [
        { name: 'name', label: 'Nombre' },
        { name: 'categoryId', label: 'Categoría', type: 'select',
            options: categories.map(category => ({ value: String(category.id), text: category.name })) },
        { name: 'description', label: 'Descripción (opcional)', type: 'textarea' },
        { name: 'imageUrl', label: 'Imagen (opcional)', help: 'Dirección de la foto: empieza con https:// o /img/.' },
        byOrder,
        visible,
    ];
}

function saveItem(method, path, values) {
    return save(method, path, { ...values, categoryId: Number(values.categoryId) }, render);
}
