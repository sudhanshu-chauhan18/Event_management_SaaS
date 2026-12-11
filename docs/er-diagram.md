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
public_slug       VARCHAR UNIQUE          -- Phase 7: shareable public id (null until first publish)
published_at      TIMESTAMP               -- Phase 7: first publish time (null if never)
registration_start DATE                   -- Phase 8: registration opens (null = from the start)
registration_end   DATE                   -- Phase 8: registration closes (null = until event)
max_registrations  INT                    -- Phase 8: hard cap across the event (null = uncapped)
created_at        TIMESTAMP NOT NULL
updated_at        TIMESTAMP NOT NULL
```

## landing_pages & landing_sections (Phase 4)

```
landing_pages
─────────────────────────────
id                BIGINT  PK
event_id          BIGINT  FK → events (fk_landing_event)  UNIQUE   -- one page per event
template          VARCHAR NOT NULL        -- CLASSIC | MODERN
primary_color     VARCHAR
secondary_color   VARCHAR
background_color  VARCHAR
text_color        VARCHAR
font_family       VARCHAR
hero_heading      VARCHAR
hero_subheading   VARCHAR
created_at        TIMESTAMP
updated_at        TIMESTAMP

landing_sections
─────────────────────────────
id                BIGINT  PK
landing_page_id   BIGINT  FK → landing_pages (fk_section_landing)
section_type      VARCHAR NOT NULL        -- ABOUT | HIGHLIGHTS | SCHEDULE | SPEAKERS | SPONSORS | GALLERY | VENUE | FAQS | CONTACT
title             VARCHAR
sort_order        INT     NOT NULL         -- vertical position
enabled           BOOLEAN NOT NULL         -- show/hide
content           TEXT                     -- JSON body (shape depends on section_type)
created_at        TIMESTAMP
updated_at        TIMESTAMP
```

## form_fields (Phase 5)

```
form_fields
─────────────────────────────
id            BIGINT  PK
event_id      BIGINT  FK → events (fk_field_event)   [indexed]
label         VARCHAR NOT NULL
field_type    VARCHAR NOT NULL        -- SHORT_TEXT | LONG_TEXT | EMAIL | PHONE | NUMBER | DROPDOWN | RADIO | CHECKBOX | DATE | FILE
required      BOOLEAN NOT NULL
sort_order    INT     NOT NULL         -- display position
placeholder   VARCHAR
help_text     VARCHAR
options       TEXT                      -- JSON array of strings (choice types only)
min_length    INT                       -- bonus custom rule (text)
max_length    INT                       -- bonus custom rule (text)
min_value     DOUBLE                    -- bonus custom rule (number)
max_value     DOUBLE                    -- bonus custom rule (number)
created_at    TIMESTAMP
updated_at    TIMESTAMP
```

## ticket_categories (Phase 6)

```
ticket_categories
─────────────────────────────
id            BIGINT  PK
event_id      BIGINT  FK → events (fk_ticket_event)   [indexed]
name          VARCHAR NOT NULL        -- "General", "VIP", …
description   VARCHAR
price         DECIMAL(10,2) NOT NULL   -- 0 = free
capacity      INT                       -- null = unlimited
sold          INT     NOT NULL          -- issued so far (incremented in Phase 8)
sort_order    INT     NOT NULL
active        BOOLEAN NOT NULL
created_at    TIMESTAMP
updated_at    TIMESTAMP
```

Computed in the API (not stored): `available = capacity − sold`,
`soldOut = sold >= capacity`, `free = price == 0`.

## registrations (Phase 8)

```
registrations
─────────────────────────────
id                  BIGINT  PK
event_id            BIGINT  FK → events (idx_reg_event)   [indexed]
ticket_category_id  BIGINT  FK → ticket_categories        -- nullable (events may have no tickets)
registration_code   VARCHAR UNIQUE (idx_reg_code)         -- "REG-XXXXXXXX"
participant_name    VARCHAR                                -- mirrored from answers (search/export)
participant_email   VARCHAR
participant_phone   VARCHAR
answers             TEXT                                   -- JSON snapshot [{fieldId,label,type,value}]
status              VARCHAR NOT NULL                       -- CONFIRMED | CANCELLED
created_at          TIMESTAMP
updated_at          TIMESTAMP
```

A registration's `ticket_category.sold` is incremented by an **atomic conditional
`UPDATE`** at sign-up time, so capacity can never be oversold.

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
