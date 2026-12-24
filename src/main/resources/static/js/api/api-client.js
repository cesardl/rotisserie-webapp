/** An answer other than success. "errors" holds one message per invalid field, if any. */
export class ApiError extends Error {
    constructor(status, problem) {
        super(problem.detail ?? 'No se pudo completar la operación. Inténtelo nuevamente.');
        this.status = status;
        this.errors = problem.errors ?? {};
    }
}

/** Every method returns the JSON of the answer, or null when it has none. */
export const api = {
    get: path => request(path),
    post: (path, body) => send('POST', path, JSON.stringify(body), 'application/json'),
    put: (path, body) => send('PUT', path, JSON.stringify(body), 'application/json'),
    /** The way Spring Security reads a login. */
    postForm: (path, fields) => send('POST', path, new URLSearchParams(fields)),
};

async function send(method, path, body, contentType) {
    if (!csrfToken()) {
        // Logging in or out deletes the token, and any answer brings a new one.
        await fetch('/api/auth/session');
    }
    const headers = { 'X-XSRF-TOKEN': csrfToken() };
    if (contentType) {
        headers['Content-Type'] = contentType;
    }
    return request(path, { method, headers, body });
}

async function request(path, options) {
    const response = await fetch(path, options);
    const json = await response.json().catch(() => null);
    if (!response.ok) {
        throw new ApiError(response.status, json ?? {});
    }
    return json;
}

function csrfToken() {
    const cookie = document.cookie.split('; ').find(entry => entry.startsWith('XSRF-TOKEN='));
    return cookie ? cookie.slice('XSRF-TOKEN='.length) : '';
}
