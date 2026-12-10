# Analytics rules

Phase 6 derives every insight from the existing task and habit records. No
counters, caches or analytics tables are stored, so the numbers cannot drift
away from the underlying data.

## Data sources

| Insight | Source |
| --- | --- |
| Daily / monthly / weekly task completion | `TaskRepository.observeTasksBetween` |
| Hourly completion patterns | `TaskRepository.observeTasksBetween` (shared with monthly completion) |
| Habit completion | `HabitLogRepository.observeLogsBetween` |
| Remaining hours in the day | `TimeProvider.nowLocal()` |

All queries are month-, week- or day-scoped, so the screen never loads the whole
history at once. Monthly completion and hourly patterns share one query through
`GetMonthlyAnalyticsUseCase`. The ViewModel subscribes with `WhileSubscribed`, so
the queries stop when the screen is off-screen.

## Task metrics

- **Total tasks (day)** — non-deleted tasks whose `scheduledDate` equals that
  day. Anytime and timed tasks are both included.
- **Completed tasks (day)** — tasks on that day with `isCompleted = true`.
- **Completion percentage** — `completed / total`, and `0%` when there are no
  tasks, so empty days never divide by zero.
- **Daily productivity** — the completion percentage for that day, paired with
  its completed and total counts.
- **Monthly completion** — the sum of completed and total tasks across every day
  of the selected month. Days without tasks are kept at `0 / 0` so charts have a
  stable shape.
- **Weekly productivity** — the same aggregation over a seven-day window starting
  on Monday. The window is derived from the real current date, independently of
  the month selected on screen.
- **Days with tasks** — days whose total is greater than zero. Only these days
  are candidates for best/worst ranking.

## Best and worst days

- **Best day** — the day with the highest completion percentage among days that
  have tasks. Ties prefer more completed tasks, then the earlier date.
- **Worst day** — the day with the lowest completion percentage among days that
  have tasks. Ties prefer fewer completed tasks, then the earlier date.
- Days without tasks are never labelled least productive.
- A single-day month shows only the best day, because best and worst are equal.

## Habit completion

- Only explicitly recorded entries count: a day marked **completed** or
  **missed**. Blank days were never recorded and are excluded instead of being
  treated as failures.
- The percentage is `completed / (completed + missed)`, and `0%` when nothing was
  recorded.
- Logs are preserved when a habit is deleted, so historical habit completion keeps
  counting those entries.

## Hourly patterns

- Tasks are grouped by `hourSlot` for the selected month.
- Only hours that contain tasks are shown, sorted ascending with the `null`
  ("Anytime") bucket last.
- Each row reports completed and total tasks for that hour.

## Remaining hours

- The "today" card shows the full hours left before midnight: `23 - hour`.
  At 00:15 it reads 23 hours; at 23:30 it reads 0 hours.
- A one-minute ticker keeps the value current while the screen is visible.

## Deleted and rescheduled tasks

- **Deleted tasks** are excluded because every repository query filters
  tombstones (`deleted_at IS NULL`).
- **Rescheduled tasks** count on their current `scheduledDate`. Moving a task to
  another day updates both days' history, which keeps analytics consistent with
  what the user sees on Home and Schedule.
- **Completed tasks** are counted by `scheduledDate`, not `completedAt`, so
  completing an old task today still improves that old day's productivity.

## Derived values

- Completion rates, best/worst days and percentages are computed from the
  observed records in `:core:model` (`DailyProgress`, `MonthlyProgress`,
  `MonthlyAnalytics`, `WeeklySummary`, `HourlyProgress`, `HabitCompletion`) and
  in the domain use cases (`GetDailyProgressUseCase`,
  `GetMonthlyAnalyticsUseCase` and its `GetMonthlyProgressUseCase` /
  `GetHourlyProgressUseCase` projections, `GetWeeklySummaryUseCase`,
  `GetHabitCompletionUseCase`).
- The feature layer only formats those values; it does not re-aggregate raw
  records or keep redundant state.
