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

## events (Phase 3)

```
events
─────────────────────────────
id                BIGINT  PK
organization_id   BIGINT  FK → organizations (fk_event_org)   [indexed]
name              VARCHAR NOT NULL
description        TEXT
category          VARCHAR
event_date        DATE
start_time        TIME
end_time          TIME
mode              VARCHAR NOT NULL        -- OFFLINE | ONLINE
venue             VARCHAR
online_url        VARCHAR
organizer_name    VARCHAR
organizer_email   VARCHAR
organizer_phone   VARCHAR
contact_email     VARCHAR
contact_phone     VARCHAR
banner_url        VARCHAR
logo_url          VARCHAR
promo_video_url   VARCHAR
status            VARCHAR NOT NULL        -- DRAFT | PUBLISHED | CLOSED | CANCELLED | TAKEN_DOWN
created_at        TIMESTAMP NOT NULL
updated_at        TIMESTAMP NOT NULL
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
