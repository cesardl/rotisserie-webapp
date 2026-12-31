import { cart } from './cart/cart.js';
import { startCart } from './cart/cart-panel.js';
import { loadMenu, showMenu } from './catalog/catalog.js';
import { showLayout } from './layout.js';

showLayout();

const content = document.getElementById('menu-content');
try {
    startCart(await reloadMenu(), reloadMenu);
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudo cargar la carta. Actualiza la página para intentarlo de nuevo.';
}

async function reloadMenu() {
    const menu = await loadMenu();
    showMenu(menu, document.getElementById('category-nav'), content, cart.add);
    if (menu.length === 0) {
        content.textContent = 'Estamos preparando la carta. Vuelve pronto.';
    }
    return menu;
}
