import { api } from '../api/api-client.js';
import { requireRole } from '../auth/auth.js';
import { el } from '../dom.js';
import { money } from '../format.js';
import { showLayout } from '../layout.js';
import { STATUSES } from '../orders/order-view.js';

const { Chart } = globalThis;

const count = new Intl.NumberFormat('es-PE').format;

// The server already sends the days of Peru, without an hour. As UTC, they stay on the same date.
const longDay = new Intl.DateTimeFormat('es-PE', { dateStyle: 'long', timeZone: 'UTC' });
const shortDay = new Intl.DateTimeFormat('es-PE', { day: 'numeric', month: 'short', timeZone: 'UTC' });

showLayout();

const content = document.getElementById('dashboard');
try {
    await requireRole('ADMIN');
    const statistics = await api.get('/api/admin/orders/statistics');
    await prepareCharts();
    show(statistics);
} catch (error) {
    console.error(error);
    content.textContent = 'No se pudieron cargar las cifras. Actualiza la página para intentarlo de nuevo.';
}

function show({ statuses, totalAmount, confirmedAmount, days, ordersByHour, products }) {
    const noOrders = 'Todavía no hay pedidos.';
    const noRecentOrders = 'No hay pedidos en estos días.';
    // On the axis there is only room for one day a week, counting back from today.
    const byDay = figure => days.map((day, index) => {
        const date = new Date(day.date);
        const tick = (days.length - 1 - index) % 7 === 0 ? shortDay.format(date) : '';
        return { label: longDay.format(date), tick, value: day[figure] };
    });

    content.replaceChildren(
        el('h2', { className: 'mb-3' }, 'Todos los pedidos'),
        el('div', { className: 'row g-4 mb-5' },
            card('col-lg-4', 'Pedidos por estado', 'Cantidad de pedidos', {
                empty: noOrders, heads: ['Estado', 'Pedidos'], format: count, chart: pie,
                rows: statuses.map(({ status, orders }) =>
                    ({ label: STATUSES[status].name, color: STATUSES[status].color, value: orders })),
            }),
            card('col-lg-8', 'Valor de los pedidos', 'En soles. El valor confirmado es el de los pedidos pagados.', {
                empty: noOrders, heads: ['Valor', 'Soles'], format: money, chart: horizontalBars,
                rows: [
                    { label: 'Valor total', value: totalAmount },
                    { label: 'Valor confirmado', value: confirmedAmount, color: STATUSES.PAID.color }],
            })),
        el('h2', { className: 'mb-1' }, `Últimos ${days.length} días`),
        el('p', { className: 'mb-3' }, longDay.formatRange(new Date(days[0].date), new Date(days.at(-1).date))),
        el('div', { className: 'row g-4' },
            card('col-lg-6', 'Pedidos por día', 'Cantidad de pedidos', {
                empty: noRecentOrders, heads: ['Día', 'Pedidos'], format: count, chart: columns, rows: byDay('orders'),
            }),
            card('col-lg-6', 'Valor por día', 'En soles', {
                empty: noRecentOrders, heads: ['Día', 'Soles'], format: money, chart: columns, rows: byDay('amount'),
            }),
            card('col-lg-6', 'Pedidos por hora', 'Cantidad de pedidos según la hora en que llegaron', {
                empty: noRecentOrders, heads: ['Hora', 'Pedidos'], format: count, chart: columns,
                rows: ordersByHour.map((orders, hour) =>
                    ({ label: `De ${hour}:00 a ${hour}:59`, tick: hour % 4 === 0 ? `${hour}:00` : '', value: orders })),
            }),
            card('col-lg-6', 'Productos más pedidos', 'Unidades', {
                empty: noRecentOrders, heads: ['Producto', 'Unidades'], format: count, chart: horizontalBars,
                rows: products.map(({ name, units }) => ({ label: name, value: units })),
            })));
}

/** The table repeats the figures, because a chart is only a picture for a screen reader. */
function card(size, title, unit, { rows, heads, format, chart, empty }) {
    const canvas = el('canvas', { role: 'img', 'aria-label': `Gráfico: ${title}` });
    const hasData = rows.some(row => row.value > 0);
    if (hasData) {
        new Chart(canvas, chart(rows, format));
    }
    return el('div', { className: size }, el('section', { className: 'chart' },
        el('h3', {}, title),
        el('p', { className: 'text-secondary' }, unit),
        ...hasData
            ? [el('div', { className: 'chart-canvas' }, canvas), table(title, heads, rows, format)]
            : [el('p', { className: 'mb-0' }, empty)]));
}

function table(title, [name, figure], rows, format) {
    return el('details', { className: 'mt-3' },
        el('summary', {}, 'Ver los datos', el('span', { className: 'visually-hidden' }, ` de ${title}`)),
        el('table', { className: 'table table-sm mt-2 mb-0' },
            el('thead', {}, el('tr', {},
                el('th', { scope: 'col' }, name), el('th', { scope: 'col', className: 'text-end' }, figure))),
            el('tbody', {}, ...rows.map(row => el('tr', {},
                el('td', {}, row.label), el('td', { className: 'price text-end' }, format(row.value)))))));
}

/** The look that all the charts share: the typeface and the colors of the house. */
async function prepareCharts() {
    const house = getComputedStyle(document.documentElement);
    Chart.defaults.font.family = 'Rubik, sans-serif';
    Chart.defaults.font.size = 13;
    Chart.defaults.color = house.getPropertyValue('--carbon');
    Chart.defaults.borderColor = house.getPropertyValue('--line');
    // Green is for the paid orders.
    Chart.defaults.backgroundColor = house.getPropertyValue('--carbon');
    Chart.defaults.locale = 'es-PE';
    Chart.defaults.maintainAspectRatio = false;
    Chart.defaults.plugins.legend.display = false;
    if (matchMedia('(prefers-reduced-motion: reduce)').matches) {
        Chart.defaults.animation = false;
    }
    // A canvas does not change its letters when the typeface arrives later. If it never does, another one is used.
    await document.fonts.load('1rem Rubik').catch(console.error);
}

function pie(rows, format) {
    return {
        type: 'pie',
        data: {
            labels: rows.map(row => `${row.label}: ${format(row.value)}`),
            datasets: [{
                data: rows.map(row => row.value),
                backgroundColor: rows.map(row => row.color),
                borderWidth: rows.length > 1 ? 2 : 0,
            }],
        },
        options: {
            plugins: {
                legend: { display: true, position: 'bottom', labels: { boxWidth: 12 } },
                tooltip: { callbacks: { title: () => '', label: item => item.label } },
            },
        },
    };
}

function columns(rows, format) {
    return bars(rows, rows.map(row => row.tick), {
        scales: {
            x: { grid: { display: false }, ticks: { autoSkip: false, maxRotation: 0 } },
            y: { beginAtZero: true, border: { display: false }, ticks: { precision: 0, maxTicksLimit: 6 } },
        },
        // The columns are thin for a finger, so the space around each one answers too.
        interaction: { mode: 'index', intersect: false },
        plugins: {
            tooltip: {
                displayColors: false,
                callbacks: { title: ([item]) => rows[item.dataIndex].label, label: item => format(item.raw) },
            },
        },
    });
}

/** Each name goes over its bar and with its value, so there is no need for axes or tooltips. */
function horizontalBars(rows, format) {
    // On a phone there is only room for about 30 letters. The table has the whole name.
    const short = name => name.length > 30 ? `${name.slice(0, 29)}…` : name;
    return bars(rows, rows.map(row => `${short(row.label)}: ${format(row.value)}`), {
        indexAxis: 'y',
        scales: {
            x: { beginAtZero: true, display: false },
            y: {
                grid: { display: false, drawTicks: false },
                border: { display: false },
                ticks: { mirror: true, padding: 0, labelOffset: -20, z: 1, font: { size: 15 } },
            },
        },
        plugins: { tooltip: { enabled: false } },
    });
}

function bars(rows, labels, options) {
    return {
        type: 'bar',
        data: {
            labels,
            datasets: [{
                data: rows.map(row => row.value),
                backgroundColor: rows.map(row => row.color ?? Chart.defaults.backgroundColor),
                borderRadius: 4,
                maxBarThickness: 16,
            }],
        },
        options,
    };
}
