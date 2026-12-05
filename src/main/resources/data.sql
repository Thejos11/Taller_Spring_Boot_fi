INSERT INTO categories (name, description)
SELECT 'Trabajo', 'Proyectos laborales y entregables'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Trabajo');

INSERT INTO categories (name, description)
SELECT 'Personal', 'Tareas del hogar y vida personal'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Personal');

INSERT INTO categories (name, description)
SELECT 'Estudio', 'Cursos, lecturas y prácticas'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Estudio');
