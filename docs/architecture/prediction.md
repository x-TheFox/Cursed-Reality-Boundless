# Movement and prediction

The server resolves movement and sends authoritative vanilla motion. Clients may preview the ability selection and interpolate normal movement. They do not independently apply the same dash displacement or cast a second projectile.

The optional early camera lead discussed in ADR 0009 remains a design option. It must clip against the first obstruction, reconcile to approved movement and return to zero on timeout, lock, server correction or camera cancellation. Until there is a measured latency benefit and a two-client collision test, the visual lead is zero.
