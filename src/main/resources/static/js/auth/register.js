import { onSubmit } from '../form.js';
import { showLayout } from '../layout.js';
import { goToStart, logIn, register } from './auth.js';

showLayout();

onSubmit(document.getElementById('register'), async registration => {
    await register(registration);
    await logIn(registration.email, registration.password);
    await goToStart();
});
