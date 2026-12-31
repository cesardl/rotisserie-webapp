import { api } from '../api/api-client.js';
import { cart } from '../cart/cart.js';

/** Resolves to { role, email }: "ADMIN", "CUSTOMER", or null when nobody is signed in. */
export const session = api.get('/api/auth/session');

/** Resolves to what the signed-in customer registered, or null for anybody else. */
export const profile = session.then(({ role }) => role === 'CUSTOMER' ? api.get('/api/customers/me') : null);

export function logIn(email, password) {
    return api.postForm('/api/auth/login', { username: email, password });
}

export function register(registration) {
    return api.post('/api/customers', registration);
}

export function logOut() {
    return api.postForm('/api/auth/logout', {});
}

/** Where people continue after logging in. Customers return to their order, if they had started one. */
export async function goToStart() {
    const { role } = await api.get('/api/auth/session');
    if (role === 'ADMIN') {
        location.assign('/admin/products.html');
    } else {
        location.assign(cart.lines().length > 0 ? '/#pedido' : '/');
    }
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
