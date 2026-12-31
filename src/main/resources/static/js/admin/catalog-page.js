import { api } from '../api/api-client.js';
import { requireRole } from '../auth/auth.js';
import { el } from '../dom.js';
import { showLayout } from '../layout.js';

const status = document.getElementById('status');

export const byOrder = { label: 'Orden en la carta', type: 'number', name: 'displayOrder', attributes: { min: 0, step: 1 } };

export const visible = { label: 'Visible en la carta', type: 'checkbox', name: 'active' };

/** Lets only the administrator in, and shows the page. "render" fills it with the current data. */
export async function startAdminPage(render) {
    showLayout();
    await refresh(async () => {
        await requireRole('ADMIN');
        await render();
    });
}

/** Creates (POST) or replaces (PUT) something, and shows the result. */
export async function save(method, path, body, render) {
    await api[method](`/api/admin/catalog${path}`, body);
    await refresh(render);
    status.textContent = 'Cambios guardados.';
}

/** Buttons to edit something, and to show or hide it. */
export function actions({ item, path, name, edit, render }) {
    const toggle = async event => {
        event.target.disabled = true;
        try {
            await save('put', path, { ...item, active: !item.active }, render);
        } catch (error) {
            status.textContent = error.message;
            event.target.disabled = false;
        }
    };
    return el('div', { className: 'admin-actions' },
        el('button', { type: 'button', className: 'btn btn-sm btn-outline-primary', 'aria-label': `Editar ${name}`, onclick: edit }, 'Editar'),
        el('button', {
            type: 'button', className: 'btn btn-sm btn-outline-secondary',
            'aria-label': `${item.active ? 'Ocultar' : 'Mostrar'} ${name}`, onclick: toggle,
        }, item.active ? 'Ocultar' : 'Mostrar'));
}

export const hiddenMark = item => item.active ? null : el('span', { className: 'hidden-mark' }, 'Oculto');

async function refresh(render) {
    status.textContent = '';
    try {
        await render();
    } catch (error) {
        console.error(error);
        status.textContent = 'No se pudo cargar la carta. Actualiza la página para intentarlo de nuevo.';
    }
}
