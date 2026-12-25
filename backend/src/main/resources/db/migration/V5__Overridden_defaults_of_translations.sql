-- Each language is overridden on its own, and keeps the default it was written against: once the application ships
-- another one, the override is outdated. The defaults that changed before are not known, so an override made earlier
-- starts from the present one. The texts are compared as bytes, since the collation ignores case and accents.
ALTER TABLE translation
    ADD overridden_default_pl VARCHAR(2000) NULL AFTER default_en,
    ADD overridden_default_en VARCHAR(2000) NULL AFTER overridden_default_pl;

UPDATE translation
SET overridden_default_pl = IF(CAST(message_pl AS BINARY) <> CAST(default_pl AS BINARY), default_pl, NULL),
    overridden_default_en = IF(CAST(message_en AS BINARY) <> CAST(default_en AS BINARY), default_en, NULL);

ALTER TABLE translation DROP COLUMN customized;
