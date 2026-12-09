# ER diagram

The schema grows each phase. Current entities:

## organizations (Phase 1)

```
organizations
─────────────────────────────
id              BIGINT  PK
name            VARCHAR NOT NULL
email           VARCHAR NOT NULL  UNIQUE (uk_org_email)
phone           VARCHAR NOT NULL
password_hash   VARCHAR NOT NULL        -- BCrypt
description     TEXT
logo_url        VARCHAR
role            VARCHAR NOT NULL        -- ORGANIZATION | ADMIN
active          BOOLEAN NOT NULL
created_at      TIMESTAMP NOT NULL
updated_at      TIMESTAMP NOT NULL
```

## Planned relationships (added as entities land)

```
organizations 1───* events
events        1───* ticket_categories
events        1───1 landing_pages      1───* landing_sections
events        1───* form_fields
events        1───* registrations       *───1 ticket_categories
```

Every row below `organizations` carries an `organization_id` (directly or via
`event`) so all data is scoped to one tenant.
