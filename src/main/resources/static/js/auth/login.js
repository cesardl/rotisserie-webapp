import { onSubmit } from '../form.js';
import { showLayout } from '../layout.js';
import { logIn } from './auth.js';

showLayout();

onSubmit(document.getElementById('login'), async ({ email, password }) => {
    await logIn(email ?? '', password ?? '');
    location.assign('/');
});
