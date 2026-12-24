import { ApiError } from './api/api-client.js';

/**
 * Runs an action when the form is submitted, once at a time. The action receives the values: text is
 * trimmed, except passwords, and null when empty. Server messages are shown next to their field, and
 * the general one in the form's element with role "alert".
 */
export function onSubmit(form, action) {
    const button = form.querySelector('[type=submit]');
    const alert = form.querySelector('[role=alert]');

    form.addEventListener('submit', async event => {
        event.preventDefault();
        button.disabled = true;
        alert.textContent = '';
        showFieldErrors(form, {});
        try {
            await action(valuesOf(form));
        } catch (error) {
            if (error instanceof ApiError) {
                showFieldErrors(form, error.errors);
                alert.textContent = error.message;
            } else {
                console.error(error);
                alert.textContent = 'No se pudo conectar con el servidor. Inténtelo nuevamente.';
            }
        } finally {
            button.disabled = false;
        }
    });
}

function valuesOf(form) {
    const values = {};
    for (const [name, value] of new FormData(form)) {
        values[name] = (form.elements[name].type === 'password' ? value : value.trim()) || null;
    }
    return values;
}

/** Each message goes to the element with "data-error-for" and the name of the field. */
export function showFieldErrors(form, errors) {
    for (const feedback of form.querySelectorAll('[data-error-for]')) {
        const field = form.elements[feedback.dataset.errorFor];
        const message = errors[feedback.dataset.errorFor] ?? '';
        feedback.textContent = message;
        field.classList.toggle('is-invalid', message !== '');
        field.setAttribute('aria-invalid', String(message !== ''));
    }
}
