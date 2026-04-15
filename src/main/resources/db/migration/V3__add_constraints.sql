ALTER TABLE users ADD CONSTRAINT check_role_valid
    CHECK (role IN ('USER', 'ADMIN'));

ALTER TABLE notifications ADD CONSTRAINT check_notification_status
    CHECK (status IN ('PENDING', 'SENT', 'FAILED'));

ALTER TABLE chat_rooms ADD CONSTRAINT check_chat_status
    CHECK (status IN ('ACTIVE', 'ARCHIVED', 'BLOCKED'));

ALTER TABLE chat_messages ADD CONSTRAINT check_message_status
    CHECK (status IN ('SENT', 'DELIVERED', 'READ'));

ALTER TABLE chat_messages ADD CONSTRAINT check_message_type
    CHECK (type IN ('TEXT', 'IMAGE', 'FILE', 'SYSTEM'));

ALTER TABLE chat_rooms ADD CONSTRAINT check_buyer_not_seller
    CHECK (buyer_id != seller_id);

ALTER TABLE bulletins ADD CONSTRAINT check_price_positive
    CHECK (price IS NULL OR price > 0);