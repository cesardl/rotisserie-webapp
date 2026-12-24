import { onSubmit } from '../form.js';
import { showLayout } from '../layout.js';
import { logIn, register } from './auth.js';

showLayout();

onSubmit(document.getElementById('register'), async registration => {
    await register(registration);
    await logIn(registration.email, registration.password);
    location.assign('/');
});
