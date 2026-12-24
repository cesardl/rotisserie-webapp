import { el } from '../dom.js';
import { MAX_QUANTITY } from './cart.js';

/** A number with buttons to change it. "onChange" receives each new value, never below "min". */
export function quantityField({ label, value = 1, min = 1, onChange = () => {} }) {
    const input = el('input', {
        type: 'number', className: 'form-control', name: 'quantity', inputMode: 'numeric',
        min, max: MAX_QUANTITY, value, required: true, 'aria-label': label,
    });
    const change = quantity => {
        input.value = Math.max(min, Math.min(MAX_QUANTITY, Math.trunc(quantity) || min));
        onChange(Number(input.value));
    };
    input.addEventListener('change', () => change(Number(input.value)));
    const step = (text, name, amount) => el('button', {
        type: 'button', className: 'btn btn-outline-primary', 'aria-label': `${name}: ${label}`,
        onclick: () => change(Number(input.value) + amount),
    }, text);
    return el('div', { className: 'input-group quantity' }, step('−', 'Quitar uno', -1), input, step('+', 'Añadir uno', 1));
}
