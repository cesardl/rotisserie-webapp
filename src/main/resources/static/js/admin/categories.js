import { api } from '../api/api-client.js';
import { el } from '../dom.js';
import { actions, byOrder, hiddenMark, save, startAdminPage, visible } from './catalog-page.js';
import { openForm } from './form-dialog.js';

const FIELDS = [
    { name: 'name', label: 'Nombre' },
    { name: 'description', label: 'Descripción (opcional)' },
    byOrder,
    visible,
];

let categories = [];

document.getElementById('create').addEventListener('click', () => openForm({
    title: 'Nueva categoría',
    fields: FIELDS,
    values: { displayOrder: Math.max(0, ...categories.map(category => category.displayOrder)) + 1, active: true },
    save: values => save('post', '/categories', values, render),
}));

await startAdminPage(render);

async function render() {
    categories = await api.get('/api/admin/catalog/categories');
    document.getElementById('categories').replaceChildren(...categories.map(row));
}

function row(category) {
    const path = `/categories/${category.id}`;
    return el('li', { className: 'admin-row' },
        el('div', { className: 'flex-fill' },
            el('strong', {}, category.name), ' ', hiddenMark(category),
            category.description && el('div', { className: 'text-secondary' }, category.description)),
        actions({
            item: category, path, name: category.name, render,
            edit: () => openForm({
                title: 'Editar categoría', fields: FIELDS, values: category,
                save: values => save('put', path, values, render),
            }),
        }));
}
