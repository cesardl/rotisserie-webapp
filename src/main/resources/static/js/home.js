import { loadMenu, showMenu } from './catalog/catalog.js';
import { showLayout } from './layout.js';

showLayout();

const content = document.getElementById('menu-content');
try {
    const menu = await loadMenu();
    showMenu(menu, document.getElementById('category-nav'), content);
    if (menu.length === 0) {
        content.textContent = 'Estamos preparando la carta. Vuelve pronto.';
    }
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudo cargar la carta. Actualiza la página para intentarlo de nuevo.';
}
