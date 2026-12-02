# ADR-0005: A demo session instead of sign-in

Status: Accepted

## Context

The backend has no authentication yet: its endpoints take a customer id and trust it. The app
still needs to know whose account it shows, across launches.

## Options considered

1. **Build sign-in in the app now**, against an identity provider, before the backend can check a
   token. Screens and a token store with nothing behind them.
2. **A fixed demo customer** compiled into the app. Every install would share one account.
3. **A session created on the device.** The first launch generates a customer id, opens an account
   for it and stores both ids.

## Decision

Option 3. `SessionRepository` holds a `Session(customerId, accountId)` in a DataStore preferences
file. `AppViewModel` shows the welcome screen while there is none. "Start over" in the settings,
and changing the backend, end the session.

## Consequences

- Each install has its own account and the whole journey works without a server-side change.
- This is not security. Anyone who knows a customer id can read that customer's data, which is
  acceptable only because the data is invented and the backend runs locally.
- Only two ids are stored on the device: no names, amounts or credentials.
- Forgetting the session orphans the account on the backend, since there is no way to sign back
  in to it.
- The seam for real sign-in exists: the rest of the app asks `SessionRepository` who the customer
  is. With OAuth 2.0 and PKCE the repository would hold tokens in the platform's secure storage,
  the HTTP client would attach them, and no screen other than the welcome screen would change.
