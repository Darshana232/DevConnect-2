-- Skill catalogue. Runs on every startup; the NOT EXISTS guard keeps it idempotent.
-- Developer and project requests refer to these rows by id (GET /api/v1/skills).
INSERT INTO skills (name, category) SELECT 'Java', 'Language' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Java'));
INSERT INTO skills (name, category) SELECT 'JavaScript', 'Language' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('JavaScript'));
INSERT INTO skills (name, category) SELECT 'TypeScript', 'Language' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('TypeScript'));
INSERT INTO skills (name, category) SELECT 'Python', 'Language' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Python'));
INSERT INTO skills (name, category) SELECT 'Go', 'Language' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Go'));
INSERT INTO skills (name, category) SELECT 'Spring Boot', 'Framework' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Spring Boot'));
INSERT INTO skills (name, category) SELECT 'React', 'Framework' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('React'));
INSERT INTO skills (name, category) SELECT 'Node.js', 'Runtime' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Node.js'));
INSERT INTO skills (name, category) SELECT 'Angular', 'Framework' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Angular'));
INSERT INTO skills (name, category) SELECT 'Django', 'Framework' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Django'));
INSERT INTO skills (name, category) SELECT 'PostgreSQL', 'Database' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('PostgreSQL'));
INSERT INTO skills (name, category) SELECT 'MySQL', 'Database' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('MySQL'));
INSERT INTO skills (name, category) SELECT 'MongoDB', 'Database' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('MongoDB'));
INSERT INTO skills (name, category) SELECT 'Redis', 'Database' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Redis'));
INSERT INTO skills (name, category) SELECT 'Docker', 'DevOps' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Docker'));
INSERT INTO skills (name, category) SELECT 'Kubernetes', 'DevOps' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Kubernetes'));
INSERT INTO skills (name, category) SELECT 'AWS', 'Cloud' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('AWS'));
INSERT INTO skills (name, category) SELECT 'Git', 'Tool' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = LOWER('Git'));
