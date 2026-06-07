-- V2__populate_db.sql
-- Populates the SpaceTravel database with initial seed data

-- 5 planets
INSERT INTO planet (id, name) VALUES
                                  ('EARTH',   'Earth'),
                                  ('MARS',    'Mars'),
                                  ('VENUS',   'Venus'),
                                  ('JUPITER', 'Jupiter'),
                                  ('SATURN',  'Saturn');

-- 10 clients
INSERT INTO client (name) VALUES
                              ('Alice Johnson'),
                              ('Bob Smith'),
                              ('Carol White'),
                              ('David Brown'),
                              ('Eva Martinez'),
                              ('Frank Wilson'),
                              ('Grace Lee'),
                              ('Henry Taylor'),
                              ('Iris Clark'),
                              ('Jack Anderson');

-- 10 tickets
INSERT INTO ticket (created_at, client_id, from_planet_id, to_planet_id) VALUES
                                                                             ('2024-01-10 08:00:00', 1,  'EARTH',   'MARS'),
                                                                             ('2024-01-15 09:30:00', 2,  'MARS',    'VENUS'),
                                                                             ('2024-02-01 11:00:00', 3,  'VENUS',   'JUPITER'),
                                                                             ('2024-02-14 14:00:00', 4,  'JUPITER', 'SATURN'),
                                                                             ('2024-03-05 07:45:00', 5,  'SATURN',  'EARTH'),
                                                                             ('2024-03-20 16:20:00', 6,  'EARTH',   'VENUS'),
                                                                             ('2024-04-01 10:10:00', 7,  'MARS',    'JUPITER'),
                                                                             ('2024-04-18 13:00:00', 8,  'VENUS',   'SATURN'),
                                                                             ('2024-05-07 08:55:00', 9,  'JUPITER', 'EARTH'),
                                                                             ('2024-05-22 12:30:00', 10, 'SATURN',  'MARS');
