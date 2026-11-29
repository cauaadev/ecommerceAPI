CREATE TABLE items (
    id         VARCHAR(8)     COLLATE utf8mb4_bin NOT NULL,
    name       VARCHAR(120)   NOT NULL,
    stock      INT            NOT NULL,
    price      DECIMAL(10, 2) NOT NULL,
    created_at DATETIME(6)    NOT NULL,
    CONSTRAINT pk_items PRIMARY KEY (id),
    CONSTRAINT ck_items_stock CHECK (stock >= 0),
    CONSTRAINT ck_items_price CHECK (price > 0)
);
