import { el } from '../dom.js';
import { onSubmit } from '../form.js';

/**
 * Opens a form over the page. Each field is { name, label, type, help, options, attributes }, where the
 * type is one of an input, "textarea" or "select". "save" receives the values, and the form closes when it
 * succeeds.
 */
export function openForm({ title, fields, values, save }) {
    const form = el('form', { noValidate: true },
        ...fields.map(field => fieldRow(field, values[field.name])),
        el('p', { role: 'alert', className: 'text-danger' }),
        el('div', { className: 'd-flex gap-2 justify-content-end' },
            el('button', { type: 'button', className: 'btn btn-outline-primary', onclick: () => dialog.close() }, 'Cancelar'),
            el('button', { type: 'submit', className: 'btn btn-primary' }, 'Guardar')));
    const dialog = el('dialog', { className: 'form-dialog', 'aria-labelledby': 'dialog-title' },
        el('h2', { id: 'dialog-title' }, title), form);
    onSubmit(form, async submitted => {
        await save(submitted);
        dialog.close();
    });
    dialog.addEventListener('close', () => dialog.remove());
    document.body.append(dialog);
    dialog.showModal();
}

function fieldRow({ name, label, type = 'text', help, options, attributes = {} }, value) {
    const id = `field-${name}`;
    const text = el('label', { htmlFor: id, className: type === 'checkbox' ? 'form-check-label' : 'form-label' }, label);
    if (type === 'checkbox') {
        return el('div', { className: 'form-check mb-3' },
            el('input', { id, name, type, className: 'form-check-input', checked: value }), text);
    }
    const common = { id, name, 'aria-describedby': `${id}-error`, ...attributes };
    let control;
    if (type === 'select') {
        control = el('select', { ...common, className: 'form-select' },
            ...options.map(option => el('option', { value: option.value, selected: option.value === String(value) }, option.text)));
    } else if (type === 'textarea') {
        control = el('textarea', { ...common, className: 'form-control', rows: 3, value: value ?? '' });
    } else {
        control = el('input', { ...common, type, className: 'form-control', value: value ?? '' });
    }
    return el('div', { className: 'mb-3' }, text, control,
        el('div', { id: `${id}-error`, className: 'invalid-feedback', 'data-error-for': name }),
        help && el('div', { className: 'form-text' }, help));
}
