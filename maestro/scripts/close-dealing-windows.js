// Closes the dealing window of the order the flow has just placed, so the flow does not have to
// wait for 14:00 London time.
//
// An order deals on the day it is placed or on the next working day, so its window is one of the
// next few days; closing a window that has no orders does nothing. Asking for all of them is
// simpler than working out the date here.
const DAYS_AHEAD = 4
const MILLIS_PER_DAY = 24 * 60 * 60 * 1000

for (let days = 0; days <= DAYS_AHEAD; days++) {
  const date = new Date(Date.now() + days * MILLIS_PER_DAY).toISOString().slice(0, 10)
  const response = http.post(DEALING_URL + '/v1/dealing-windows/' + date + '/close', { body: '' })
  if (!response.ok) {
    throw new Error('Closing the dealing window of ' + date + ' failed with status ' + response.status)
  }
}
