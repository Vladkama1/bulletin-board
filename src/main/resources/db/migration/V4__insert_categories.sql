INSERT INTO categories (name, level, created_at) VALUES
                                                     ('Транспорт', 1, CURRENT_TIMESTAMP),
                                                     ('Недвижимость', 1, CURRENT_TIMESTAMP),
                                                     ('Электроника', 1, CURRENT_TIMESTAMP);

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Автомобили', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Транспорт';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Мотоциклы и мототехника', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Транспорт';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Велосипеды', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Транспорт';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Квартиры', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Недвижимость';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Комнаты', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Недвижимость';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Дома', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Недвижимость';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Телефоны', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Электроника';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Компьютеры', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Электроника';

INSERT INTO categories (name, parent_id, level, created_at)
SELECT 'Аудио и видео', id, 2, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Электроника';