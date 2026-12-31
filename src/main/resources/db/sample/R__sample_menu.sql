-- Sample menu for development, loaded only with the "dev" profile. It descends from the products of the
-- original application (2010), regrouped as items with variants. Prices are fictitious, in soles.
-- Rows that already exist are left alone, so it can run again after this file changes.

INSERT INTO menu_category (name, description, display_order, active)
VALUES ('Pollos a la brasa', 'Marinados 24 horas y dorados al carbón', 1, TRUE),
       ('Combos familiares', 'Para compartir en la mesa', 2, TRUE),
       ('Parrillas', 'Directo de las brasas', 3, TRUE),
       ('Acompañamientos', 'El complemento de siempre', 4, TRUE),
       ('Bebidas', 'Bien heladas', 5, TRUE)
ON CONFLICT (name) DO NOTHING;

INSERT INTO menu_item (category_id, name, description, image_url, display_order, active)
SELECT c.id, s.name, s.description, s.image_url, s.display_order, TRUE
FROM (VALUES
    ('Pollos a la brasa', 'Pollo a la brasa', 'Nuestra receta de la casa, con papas fritas, ensalada fresca y todas las cremas.', '/img/menu/pollo.svg', 1),
    ('Pollos a la brasa', 'Mostrito', 'Un cuarto de pollo a la brasa sobre arroz chaufa, con papas fritas.', '/img/menu/mostrito.svg', 2),
    ('Combos familiares', 'Combo familiar', 'Un pollo entero con papas familiares, ensalada y gaseosa de 1,5 litros.', '/img/menu/combo.svg', 1),
    ('Combos familiares', 'Combo dúo', 'Medio pollo con papas, ensalada y dos bebidas personales.', '/img/menu/combo-duo.svg', 2),
    ('Parrillas', 'Anticuchos', 'Dos palitos marinados en ají panca, con papa dorada y choclo.', '/img/menu/anticuchos.svg', 1),
    ('Parrillas', 'Brochetas', 'Dos brochetas con pimiento y cebolla, acompañadas de papas fritas.', '/img/menu/brochetas.svg', 2),
    ('Parrillas', 'Mollejitas', 'Doradas a la parrilla, acompañadas de papas fritas.', '/img/menu/mollejitas.svg', 3),
    ('Parrillas', 'Chorizos', 'Dos chorizos parrilleros con papas fritas y chimichurri.', '/img/menu/chorizos.svg', 4),
    ('Acompañamientos', 'Papas fritas', 'Papa amarilla, cortada y frita al momento.', '/img/menu/papas.svg', 1),
    ('Acompañamientos', 'Ensalada mixta', 'Lechuga, tomate, pepino, palta y vinagreta de la casa.', '/img/menu/ensalada.svg', 2),
    ('Acompañamientos', 'Arroz chaufa', 'Salteado al wok con cebollita china y tortilla de huevo.', '/img/menu/arroz.svg', 3),
    ('Bebidas', 'Inka Kola', 'La bebida de sabor nacional.', '/img/menu/inka-kola.svg', 1),
    ('Bebidas', 'Coca-Cola', 'La clásica, bien helada.', '/img/menu/coca-cola.svg', 2),
    ('Bebidas', 'Chicha morada', 'Hecha en casa con maíz morado, piña y limón.', '/img/menu/chicha.svg', 3)
) AS s (category, name, description, image_url, display_order)
JOIN menu_category c ON c.name = s.category
ON CONFLICT (category_id, name) DO NOTHING;

INSERT INTO menu_item_variant (menu_item_id, name, description, price, active)
SELECT i.id, s.name, s.description, s.price, TRUE
FROM (VALUES
    ('Pollo a la brasa', 'Pollo entero', 'Para 4 personas', 74.90),
    ('Pollo a la brasa', 'Medio pollo', 'Para 2 personas', 42.90),
    ('Pollo a la brasa', 'Un cuarto de pollo', 'Personal', 24.90),
    ('Pollo a la brasa', 'Un octavo de pollo', 'Para niños', 15.90),
    ('Mostrito', 'Personal', NULL, 27.90),
    ('Mostrito', 'Para compartir', 'Medio pollo', 52.90),
    ('Combo familiar', 'Clásico', NULL, 89.90),
    ('Combo familiar', 'Con chaufa', 'Suma un arroz chaufa familiar', 109.90),
    ('Combo dúo', 'Clásico', NULL, 52.90),
    ('Anticuchos', 'De corazón', NULL, 28.90),
    ('Anticuchos', 'De lomo', NULL, 36.90),
    ('Brochetas', 'De pollo', NULL, 26.90),
    ('Brochetas', 'De lomo', NULL, 35.90),
    ('Mollejitas', 'De pollo', NULL, 22.90),
    ('Mollejitas', 'De res', NULL, 26.90),
    ('Chorizos', 'Dos unidades', NULL, 19.90),
    ('Papas fritas', 'Personal', NULL, 9.90),
    ('Papas fritas', 'Familiar', 'Para 4 personas', 18.90),
    ('Ensalada mixta', 'Personal', NULL, 10.90),
    ('Ensalada mixta', 'Familiar', 'Para 4 personas', 19.90),
    ('Arroz chaufa', 'Personal', NULL, 12.90),
    ('Arroz chaufa', 'Familiar', 'Para 4 personas', 23.90),
    ('Inka Kola', '1 litro', NULL, 8.50),
    ('Inka Kola', '1,5 litros', NULL, 10.50),
    ('Inka Kola', '2 litros', NULL, 13.50),
    ('Coca-Cola', '1 litro', NULL, 8.50),
    ('Coca-Cola', '1,5 litros', NULL, 10.50),
    ('Coca-Cola', '2 litros', NULL, 13.50),
    ('Chicha morada', 'Vaso', NULL, 6.90),
    ('Chicha morada', 'Jarra de 1 litro', NULL, 16.90)
) AS s (item, name, description, price)
JOIN menu_item i ON i.name = s.item
ON CONFLICT (menu_item_id, name) DO NOTHING;
