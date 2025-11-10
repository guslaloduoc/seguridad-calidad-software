-- V2: Seed Initial Recipes Data
-- Inserts 10 sample recipes with variety in types, countries, and difficulties

INSERT INTO receta (nombre, tipo, ingredientes, pais, dificultad, tiempo_min, popular, fecha_publicacion, imagen_url) VALUES
-- Recetas Populares (3)
('Empanadas de Pino', 'Plato Principal', 'Carne molida, cebolla, aceitunas, huevo duro, pasas, comino, ají de color, masa de empanada', 'Chile', 'MEDIA', 90, TRUE, '2025-01-05', '/images/empanadas.jpg'),

('Tiramisú Clásico', 'Postre', 'Bizcochos de soletilla, café espresso, mascarpone, huevos, azúcar, cacao en polvo, amaretto', 'Italia', 'MEDIA', 60, TRUE, '2025-01-10', '/images/tiramisu.jpg'),

('Tacos al Pastor', 'Plato Principal', 'Carne de cerdo marinada, piña, cilantro, cebolla, tortillas de maíz, salsa roja, limón', 'México', 'MEDIA', 120, TRUE, '2025-01-15', '/images/tacos.jpg'),

-- Recetas Recientes (3)
('Ceviche Peruano', 'Entrada', 'Pescado fresco, limón, cebolla morada, ají limo, cilantro, camote, choclo, sal', 'Perú', 'FACIL', 30, FALSE, '2025-01-20', '/images/ceviche.jpg'),

('Risotto de Hongos', 'Plato Principal', 'Arroz arborio, hongos variados, vino blanco, caldo de vegetales, parmesano, mantequilla, cebolla', 'Italia', 'DIFICIL', 45, FALSE, '2025-01-22', '/images/risotto.jpg'),

('Brownies de Chocolate', 'Postre', 'Chocolate amargo, mantequilla, azúcar, huevos, harina, cacao en polvo, nueces', 'Estados Unidos', 'FACIL', 40, FALSE, '2025-01-25', '/images/brownies.jpg'),

-- Recetas Adicionales (4)
('Paella Valenciana', 'Plato Principal', 'Arroz, pollo, conejo, judías verdes, garrofón, azafrán, pimentón, aceite de oliva', 'España', 'DIFICIL', 90, FALSE, '2024-12-20', '/images/paella.jpg'),

('Sushi Roll California', 'Entrada', 'Arroz para sushi, alga nori, surimi, palta, pepino, vinagre de arroz, wasabi, jengibre', 'Japón', 'MEDIA', 50, FALSE, '2024-12-15', '/images/sushi.jpg'),

('Pastel de Choclo', 'Plato Principal', 'Choclo, carne molida, pollo, cebolla, pasas, aceitunas, huevo, albahaca, azúcar', 'Chile', 'MEDIA', 80, FALSE, '2024-11-30', '/images/pastel-choclo.jpg'),

('Crème Brûlée', 'Postre', 'Crema de leche, yemas de huevo, azúcar, vainilla, azúcar morena para caramelizar', 'Francia', 'DIFICIL', 180, FALSE, '2024-11-15', '/images/creme-brulee.jpg');

-- Verify insertion
SELECT COUNT(*) as total_recetas FROM receta;
