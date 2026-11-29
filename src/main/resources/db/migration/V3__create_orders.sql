CREATE TABLE orders (
    id             VARCHAR(67)    COLLATE utf8mb4_bin NOT NULL,
    user_id        VARCHAR(16)    COLLATE utf8mb4_bin NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    payment_method VARCHAR(20)    NOT NULL,
    total          DECIMAL(12, 2) NOT NULL,
    created_at     DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,
    CONSTRAINT pk_orders PRIMARY KEY (id),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'PAID', 'CANCELED')),
    CONSTRAINT ck_orders_payment_method CHECK (payment_method IN ('PIX', 'CARD'))
);

CREATE INDEX idx_orders_user_id ON orders (user_id);

CREATE TABLE order_items (
    id         BIGINT         NOT NULL AUTO_INCREMENT,
    order_id   VARCHAR(67)    COLLATE utf8mb4_bin NOT NULL,
    item_id    VARCHAR(8)     COLLATE utf8mb4_bin NOT NULL,
    quantity   INT            NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_order_items PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_items_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT uk_order_items_order_item UNIQUE (order_id, item_id),
    CONSTRAINT ck_order_items_quantity CHECK (quantity > 0)
);
