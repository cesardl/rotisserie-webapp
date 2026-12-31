import { api } from '../api/api-client.js';
import { onSubmit } from '../form.js';
import { showLayout } from '../layout.js';
import { goToStart, logIn } from './auth.js';

showLayout();

onSubmit(document.getElementById('register'), async registration => {
    await api.post('/api/customers', registration);
    await logIn(registration.email, registration.password);
    await goToStart();
});
