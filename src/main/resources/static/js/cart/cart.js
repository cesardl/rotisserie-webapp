/**
 * What the visitor wants to order, kept in the browser until they send it. It only holds variant ids and
 * quantities: names and prices always come from the menu.
 */
const KEY = 'cart';
const listeners = [];

/** The limit of the server. */
export const MAX_QUANTITY = 50;

export const cart = {
    /** Returns [{ variantId, quantity }]. */
    lines: read,

    add(variantId, quantity) {
        const current = read().find(line => line.variantId === variantId)?.quantity ?? 0;
        cart.set(variantId, current + quantity);
    },

    /** A quantity of 0 removes the line. */
    set(variantId, quantity) {
        const lines = read();
        const line = lines.find(candidate => candidate.variantId === variantId);
        const limited = Math.min(quantity, MAX_QUANTITY);
        if (line) {
            line.quantity = limited;
        } else {
            lines.push({ variantId, quantity: limited });
        }
        write(lines.filter(({ quantity: units }) => units > 0));
    },

    clear: () => write([]),

    onChange: listener => listeners.push(listener),
};

function read() {
    try {
        return JSON.parse(localStorage.getItem(KEY)) ?? [];
    } catch {
        return [];
    }
}

function write(lines) {
    localStorage.setItem(KEY, JSON.stringify(lines));
    listeners.forEach(listener => listener());
}

// Another tab of the same browser changed it.
window.addEventListener('storage', event => {
    if (event.key === KEY) {
        listeners.forEach(listener => listener());
    }
});
