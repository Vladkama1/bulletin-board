CREATE TABLE IF NOT EXISTS ratings (
                                       id BIGSERIAL PRIMARY KEY,
                                       seller_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                       rater_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                       bulletin_id BIGINT REFERENCES bulletins(id) ON DELETE SET NULL,
                                       score INTEGER NOT NULL CHECK (score BETWEEN 1 AND 5),
                                       type VARCHAR(50) NOT NULL DEFAULT 'SELLER',
                                       comment VARCHAR(500),
                                       verified BOOLEAN DEFAULT FALSE,
                                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reviews (
                                       id BIGSERIAL PRIMARY KEY,
                                       seller_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                       buyer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                       bulletin_id BIGINT REFERENCES bulletins(id) ON DELETE SET NULL,
                                       content TEXT NOT NULL,
                                       rating INTEGER CHECK (rating BETWEEN 1 AND 5),
                                       status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                       rejection_reason VARCHAR(500),
                                       moderator_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
                                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       moderated_at TIMESTAMP
);

CREATE INDEX idx_ratings_seller_id ON ratings(seller_id);
CREATE INDEX idx_ratings_rater_id ON ratings(rater_id);
CREATE INDEX idx_ratings_bulletin_id ON ratings(bulletin_id);
CREATE INDEX idx_reviews_seller_id ON reviews(seller_id);
CREATE INDEX idx_reviews_buyer_id ON reviews(buyer_id);
CREATE INDEX idx_reviews_status ON reviews(status);
CREATE INDEX idx_reviews_bulletin_id ON reviews(bulletin_id);