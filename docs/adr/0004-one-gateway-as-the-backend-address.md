# ADR-0004: Talk to the backend through its gateway only

Status: Accepted

## Context

The backend is several services: accounts, ledger (deposits and payments), dealing, portfolio and
a simulated bank. Each listens on its own port. The app needs something from all of them.

## Options considered

1. **The app knows every service.** One base URL per service in the app's configuration. The
   split of the backend leaks into every installed copy of the app, and moving an endpoint
   between services means a release.
2. **A backend for frontend**: a service written for this app that calls the others and returns
   exactly what each screen needs. Fewer requests per screen and a place for app-specific logic,
   at the price of another service to write, deploy and keep in step.
3. **The backend's API gateway.** One address; the gateway routes by path to the right service
   and adds nothing.

## Decision

Option 3. The app is configured with one base URL. Repositories only state paths such as
`v1/accounts`; where a path is served is the backend's business. The base URL is asked before
every request, so the settings can point the app at another gateway without a restart.

## Consequences

- One address makes the app simple to configure, including on a real phone, and keeps HTTPS, rate
  limits and authentication in one place on the backend when they arrive.
- Screens that need several kinds of data make several requests. The pot screen makes five, in
  parallel. A backend for frontend would make one; with a handful of pots on a local network the
  difference does not matter, and it is the first thing to revisit if it does.
- Composition happens on the device: the pot screen joins holdings with the instrument catalogue
  to show names instead of ISINs. That logic would move to the server with option 2.
- One exception: the end-to-end flows call the dealing service directly to close the dealing
  window. That endpoint is an operator's tool and is deliberately not routed by the gateway.
