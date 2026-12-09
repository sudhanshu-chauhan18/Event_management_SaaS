# Assumptions

Where the brief left a decision open, these are the choices made (the brief says:
"make a reasonable assumption and write it down").

1. **Auth model = JWT (stateless).** A single access token (24h) returned on
   login, sent as `Authorization: Bearer <token>`. No refresh token (kept simple
   for the assignment scope).
2. **One user per organization.** The sign-up form models the organization and
   its login as one account (the org's email + password). Multi-user orgs are out
   of scope.
3. **File storage is local** under `backend/uploads/`, served at `/uploads/**`.
   Behind a `StorageService` interface so Cloudinary/S3 can be dropped in.
4. **Email** uses Mailtrap SMTP when configured; otherwise emails are logged to
   the console so the flow is always demonstrable without secrets.
5. **Free events only** — no payment, per the brief. "Ticket categories" are
   capacity buckets, not paid tickers.
6. **Public event URL** uses a human-readable slug derived from the event name
   (e.g. `/event/techfest-2027`), made unique with a short suffix on collision.
7. **Database default is MySQL;** H2 is provided only as a `dev` convenience.
8. **Timezone:** timestamps stored in UTC; dates/times entered are treated in the
   server's locale for display. (Noted as a simplification.)

_Added to as later phases introduce new decisions._
