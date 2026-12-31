import { el } from '../dom.js';
import { showLayout } from '../layout.js';
import { profile, requireRole } from './auth.js';

showLayout();

const content = document.getElementById('profile');
try {
    await requireRole('CUSTOMER');
    const { firstName, lastName, phoneNumber, email } = await profile;
    content.replaceChildren(el('dl', {},
        ...field('Nombres', firstName),
        ...field('Apellidos', lastName),
        ...field('Teléfono', phoneNumber ?? 'No registraste ninguno'),
        ...field('Correo', email)));
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudieron cargar tus datos. Actualiza la página para intentarlo de nuevo.';
}

function field(label, value) {
    return [
        el('dt', { className: 'fw-normal text-secondary' }, label),
        el('dd', { className: 'fs-5 mb-3 text-break' }, value)];
}
