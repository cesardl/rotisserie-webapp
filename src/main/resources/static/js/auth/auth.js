import { api } from '../api/api-client.js';

/** Resolves to { role, email }: "ADMIN", "CUSTOMER", or null when nobody is signed in. */
export const session = api.get('/api/auth/session');

export function logIn(email, password) {
    return api.postForm('/api/auth/login', { username: email, password });
}

export function register(registration) {
    return api.post('/api/customers', registration);
}

export function logOut() {
    return api.postForm('/api/auth/logout', {});
}

/** Sends people away from a page that is not for them. The server decides what they can really do. */
export async function requireRole(role) {
    const { role: current } = await session;
    if (current !== role) {
        location.replace(current ? '/' : '/login.html');
        // The page is about to change, so nothing after this should run.
        await new Promise(() => {});
    }
}
