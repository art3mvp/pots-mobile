# ADR-0002: MVVM with one state object per screen

Status: Accepted

## Context

Every screen shows data from the backend, reacts to input and survives a rotation. Screens should
be testable without a device, and a screenshot test must be able to draw any state on demand.

## Options considered

1. **State in composables** (`remember`, effects that call repositories). Little code, but logic
   is tied to the user interface, lost on rotation, and only testable through it.
2. **MVVM with several observable fields** per view model. Familiar, but the screen can observe
   combinations that never exist together, such as loading and error at once.
3. **MVVM with a single immutable state** per screen and events going up as function calls.
4. **MVI with a reducer and explicit intent classes.** The same data flow as option 3 with more
   ceremony: an intent class per event and a reducer in between.

## Decision

Option 3. Each screen has three parts:

- `XViewModel` exposes one `StateFlow<XUiState>` and one function per user action. It talks to
  repository interfaces of the domain, never to the data layer.
- `XUiState` is immutable. Where a screen has distinct phases it is a sealed interface
  (`Loading`, `Content`, `Error`, or the steps of a deposit), so an impossible combination cannot
  be expressed.
- `XScreen(state, callbacks)` is a stateless composable. `XRoute` connects it to the view model.

Data flows down as state and events flow up as calls. Dependencies are injected with Koin, in one
package that is the only one allowed to see the data layer; a Konsist test enforces it.

## Consequences

- View models are tested as plain classes with fakes and virtual time. Screens are tested by
  handing them a state, and every screenshot is one line.
- A deposit, which is a small state machine, reads as one: each step is a type.
- More types than option 1: a state class and a route function for every screen.
- One-off events such as "navigate after saving" are modelled as state (`createdPotId`) and
  consumed by the route. That avoids lost events, at the cost of looking unusual at first.
- If a screen grows many interacting inputs, a reducer (option 4) can be introduced inside its
  view model without changing the screen.
