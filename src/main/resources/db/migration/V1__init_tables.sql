CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     name VARCHAR(255) NOT NULL,
                                     email VARCHAR(255) NOT NULL UNIQUE,
                                     phone_number VARCHAR(50),
                                     password VARCHAR(255) NOT NULL,
                                     role VARCHAR(50) NOT NULL DEFAULT 'USER',
                                     enabled BOOLEAN DEFAULT TRUE,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
                                          id BIGSERIAL PRIMARY KEY,
                                          name VARCHAR(255) NOT NULL,
                                          parent_id BIGINT,
                                          level INTEGER,
                                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS bulletins (
                                         id BIGSERIAL PRIMARY KEY,
                                         title VARCHAR(255) NOT NULL,
                                         description TEXT NOT NULL,
                                         price DOUBLE PRECISION,
                                         contacts VARCHAR(255) NOT NULL,
                                         user_id BIGINT NOT NULL,
                                         category_id BIGINT NOT NULL,
                                         views INTEGER DEFAULT 0,
                                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                                         FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS comments (
                                        id BIGSERIAL PRIMARY KEY,
                                        content TEXT NOT NULL,
                                        user_id BIGINT NOT NULL,
                                        bulletin_id BIGINT NOT NULL,
                                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                                        FOREIGN KEY (bulletin_id) REFERENCES bulletins(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS images (
                                      id BIGSERIAL PRIMARY KEY,
                                      file_name VARCHAR(255) NOT NULL,
                                      file_path VARCHAR(500) NOT NULL,
                                      file_type VARCHAR(100),
                                      file_size BIGINT,
                                      bulletin_id BIGINT NOT NULL,
                                      uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      FOREIGN KEY (bulletin_id) REFERENCES bulletins(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notifications (
                                             id BIGSERIAL PRIMARY KEY,
                                             user_id BIGINT NOT NULL,
                                             email VARCHAR(255) NOT NULL,
                                             subject VARCHAR(255) NOT NULL,
                                             content TEXT NOT NULL,
                                             type VARCHAR(50),
                                             status VARCHAR(50) DEFAULT 'PENDING',
                                             attempt_count INTEGER DEFAULT 0,
                                             sent_at TIMESTAMP,
                                             error_message TEXT,
                                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_rooms (
                                          id BIGSERIAL PRIMARY KEY,
                                          buyer_id BIGINT NOT NULL,
                                          seller_id BIGINT NOT NULL,
                                          bulletin_id BIGINT NOT NULL,
                                          status VARCHAR(50) DEFAULT 'ACTIVE',
                                          last_message TEXT,
                                          last_message_at TIMESTAMP,
                                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
                                          FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_messages (
                                             id BIGSERIAL PRIMARY KEY,
                                             chat_room_id BIGINT NOT NULL,
                                             sender_id BIGINT NOT NULL,
                                             content TEXT NOT NULL,
                                             type VARCHAR(50) DEFAULT 'TEXT',
                                             status VARCHAR(50) DEFAULT 'SENT',
                                             delivered_at TIMESTAMP,
                                             read_at TIMESTAMP,
                                             file_url VARCHAR(500),
                                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             FOREIGN KEY (chat_room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
                                             FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
                                                     id BIGSERIAL PRIMARY KEY,
                                                     token VARCHAR(255) NOT NULL UNIQUE,
                                                     user_id BIGINT NOT NULL,
                                                     expiry_date TIMESTAMP NOT NULL,
                                                     used BOOLEAN DEFAULT FALSE,
                                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                     FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);