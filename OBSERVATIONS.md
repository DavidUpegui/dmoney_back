# Observations

A scratchpad for cross-cutting observations, not a task list. Add a dated
one-liner when you notice something that shouldn't be fixed right now; delete
the line once it's resolved. Feature-specific "not now" items belong in a
spec's "Out of Scope", not here.

## 2026-12-08

- Deleting a category or subcategory with movements is blocked with `409`.
  The parked design is a reassignment flow: the delete accepts a destination
  category/subcategory (or a dedicated "move movements" step) so the user picks
  where the movements go instead of being blocked. It needs a contract change
  and a matching front-end flow; see `specs/004-categories/spec.md`.
