INSERT INTO cities (id, name)
VALUES (1, 'г. Ярославль')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO cities (id, name)
VALUES (2, 'г. Тутаев')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO streets (id, name, city_id)
VALUES (1, 'ул. Ленина', 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO streets (id, name, city_id)
VALUES (2, 'пр-т Фрунзе', 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO streets (id, name, city_id)
VALUES (3, 'ул. Юности', 2)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

INSERT INTO houses (id, number, street_id)
VALUES (1, '1A', 1)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO houses (id, number, street_id)
VALUES (2, '12', 1)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO houses (id, number, street_id)
VALUES (3, '5 стр. 1', 1)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO houses (id, number, street_id)
VALUES (4, '10', 2)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO houses (id, number, street_id)
VALUES (5, '5', 3)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (1, 1, 1, 55.2)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (2, 1, 2, 40.6)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (3, 1, 3, 66.4)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (4, 2, 1, 34.2)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (5, 2, 2, 43.1)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (6, 5, 1, 56.2)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;

INSERT INTO apartments (id, house_id, number, area)
VALUES (7, 5, 1, 32.6)
ON CONFLICT (id) DO UPDATE SET number = EXCLUDED.number;


