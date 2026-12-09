# ER diagram

The schema grows each phase. Current entities and relationships:

```
(Phase 0: no domain entities yet — scaffolding only.)
```

Planned relationships (filled in as entities land):

```
Organization 1───* Event
Event 1───* TicketCategory
Event 1───1 LandingPage 1───* LandingSection
Event 1───* FormField
Event 1───* Registration *───1 TicketCategory
```

Full column-level diagram is added in Phase 1 (Organization) onward.
