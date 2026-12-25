-- The texts of the interface: what the code brings, and what an administrator made of it. A key is compared to the letter.
CREATE TABLE translation
(
    translation_key VARCHAR(100) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    message_pl      VARCHAR(2000)                                      NOT NULL,
    message_en      VARCHAR(2000)                                      NOT NULL,
    default_pl      VARCHAR(2000)                                      NOT NULL,
    default_en      VARCHAR(2000)                                      NOT NULL,
    customized      BOOLEAN                                            NOT NULL,
    updated_at      DATETIME(6)                                        NOT NULL,
    CONSTRAINT pk_translation PRIMARY KEY (translation_key)
);
