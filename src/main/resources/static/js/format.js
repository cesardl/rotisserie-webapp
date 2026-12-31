const soles = new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' });
const lima = new Intl.DateTimeFormat('es-PE', { dateStyle: 'long', timeStyle: 'short', timeZone: 'America/Lima' });

export const money = amount => soles.format(amount);

export const dateTime = instant => lima.format(new Date(instant));
