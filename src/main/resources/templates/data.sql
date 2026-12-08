INSERT INTO app_users (name, email, password_hash)
VALUES ('猿舘 風人', 'k.sarudate.sys24@morijyobi.ac.jp', '$2a$10$dummyPasswordHashForTaro');

CREATE TABLE app_users
(
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE items
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    seller_id   BIGINT       NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    price       INTEGER      NOT NULL CHECK (price >= 0),
    status      VARCHAR(20)  NOT NULL DEFAULT 'LISTING'
        CHECK (status IN ('LISTING', 'SOLD')),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_items_seller
        FOREIGN KEY (seller_id)
            REFERENCES app_users (id)
            ON DELETE CASCADE
);

CREATE TABLE purchases
(
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id      BIGINT    NOT NULL UNIQUE,
    buyer_id     BIGINT    NOT NULL,
    purchased_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_purchases_item
        FOREIGN KEY (item_id)
            REFERENCES items (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_purchases_buyer
        FOREIGN KEY (buyer_id)
            REFERENCES app_users (id)
            ON DELETE CASCADE
);

INSERT INTO items (seller_id, title, description, price, status)
VALUES ((SELECT id FROM app_users ORDER BY id LIMIT 1), 'ワイヤレスイヤホン', '半年ほど使用しました。動作確認済みです。', 3000, 'LISTING' ),
(
    (SELECT id FROM app_users ORDER BY id LIMIT 1),
    'Java入門書',
    '授業で使用しました。書き込みはありません。',
    1500,
    'LISTING'
),
(
    (SELECT id FROM app_users ORDER BY id LIMIT 1),
    'マグカップ',
    '未使用品です。',
    800,
    'LISTING'
);