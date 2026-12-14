# Notes / open questions

Running list of things to verify against the real world. bookdb on jerry is
the source of truth (the Google Sheets are stale artifacts — historical
reference only, never a correcting mechanism); fixes land in bookdb via the
dashboard's Books tab or NocoDB and reach `data/bookdb.json` on the next
publish.

## To check

- **Hunger Games — second prequel ownership.** Verify whether *Sunrise on the
  Reaping* (Suzanne Collins, Hunger Games Prequels #2) is actually owned. The
  register marks it Owned, Media Print, owner butthead, not read — and the
  Hunger Games Prequels count of 2 owned depends on that being right. If it
  isn't on the shelf, clear Owned via the Books tab ✎.
  *(2026-09-02: John will check once the books are out of moving transit.)*

- **Vinland Saga (settled 2026-10-07).** The register's Vinland Saga Vol
  1-29 are the tankobon numbers, by design — never renumber them (John).
  Kodansha's two-in-one hardcovers are omnibus copies "Vinland Saga N"
  holding tankobon 2N-1 and 2N, filed like the Gantz omnibuses: hardcovers
  1-14 are recorded (the five from Tombolo order #14587773 dated 2025-08-13,
  the other nine undated); hardcover 15, due 2026-10-13, holds Vol 29, which
  is tracked but not owned so it shows on Coming Up. The series row carries
  the convention in its notes. (The history import had briefly linked the
  Tombolo hardcover numbers to tankobon rows of the same number; undone.)

- **Tombolo history, settled 2026-10-07:** Moss'd in Space (#15281, dated by
  the order-date rule), Ender's Tribe (#15282, universe Ender, series not
  set) and Legacies of Betrayal (#15283, Witness Trilogy #3) are in hand and
  linked to their lines. The "new Anthony Ryan book from TBB" is *Upon the
  Forge of Battle* (#15130), already arrived 2026-09-30 through TBB order
  #TBBSUB730074 — nothing to do unless John meant another book.

- **Acquisition dating rule (John, 2026-10-06/07).** An acquisition means the
  book is in hand; an open pre-order gets an order record only. When the day
  a book came home is not known, its ORDER date stands in — but only for a
  book that was in print when ordered. A pre-order's order date is months
  before the book existed, so pre-ordered books keep an UNDATED acquisition
  (owned, no date) unless John names the pickup day. The Tombolo import's
  acquisitions follow this (61 dated 2025, 10 dated 2026, 21 undated
  pre-orders); books whose date it filled say `acquired_date_src =
  order-date`. Release dates are never substituted. Legacies of Betrayal
  (Witness Trilogy #3, Malazan) is back to an open order — not in hand yet.

- **Spawn Origins numbering (settled 2026-10-06).** The register's Spawn
  Origins Vol N follow Wikipedia's *Spawn (character) › Collected editions*
  hardcover list — Spawn: Origins Collection, Book N (Book 1 = #1-12 …
  Book 16 = #189-200, Book 17 = #201-212), not the paperbacks and not the
  Deluxe Editions, which cut the run 25 issues at a time. The Tombolo Deluxe
  Volume 8 (SPAWN #176-200) is therefore a copy holding Vol 15 and Vol 16
  whole plus #176 from Vol 14; Vol 15/16 carry that in their notes. The
  other deluxe editions from the history are resolved the same way: the Pink
  Ranger Deluxe holds MMPR: Pink + The Return; the Recharged Deluxe holds
  Recharged Vol 1-3 (MMPR #101-110); the Image Die hardcover holds Die Vol
  1-4 (DIE #1-20). Darkest Hour Deluxe (#15272, John's read item) carries
  MMPR #111-122, the issues of Recharged Vol 4-6 — left as John set it.

- **Register spellings fixed from Tombolo's catalogue (2026-10-06):**
  "Pretenders to the Trhone of God" → Throne, "Batman 89 Echos" → Echoes,
  "In the Shadows of their Dying" → Shadow; old spellings kept as title
  aliases. Also seen: Shereen's "Lore Olympus: Volume Eleven" row (#15126)
  breaks the "Lore Olympus Vol N" naming of the rest of the series.

- **Book Orders — duplicate Sun Eater order.** Two active unfulfilled orders
  both say "The Sun Eater 6-7": #TBBSUB751375 (July 1, 2026, order id 64) and
  #TBBSUB795281 (2026-08-03, order id 165). Different order numbers, so one
  was probably re-placed or double-logged. John: tap the order in
  Log → Orders and use **Cancel order** (added 2026-09-09) on whichever
  isn't the live one — it drops from the open list and shows Cancelled in
  history.

- **TBR: In progress layout, Reading now vs Next up, Sync Goodreads
  (2026-10-08).** In progress is the same grid as the other TBR sections
  again; a universe box spans one column per series (capped at the row —
  `--span` is set by renderTBR from the grid's width, and a resize that
  changes the column count re-renders). The flex flow of 09-24/27 left an
  empty slot beside every box and ragged rows ("still kinda looks off"). A
  queued book that is on the Goodreads currently-reading shelf, or already
  read, shows under Reading now only; its queue row stays until the finish
  lands — apply_finished and an approved sync_finished proposal both drop
  it now (Glinda of Oz sat under both). The TBR heading carries the same
  ⟳ Sync Goodreads as Log › Books (a sync_request event; jerry runs both
  feeds within a minute or two, then publishes — reload after). Also:
  index.html carried a raw NUL byte (a heredoc had turned a `'\0'` literal
  into the byte — the same JS string) that made grep call the file binary;
  it is the escape again.

- **Owned by format, the Digital room, physical copies (2026-10-08).** The
  bundle's Books rows carry `Formats` (the book's media plus every other
  format among its acquisitions — an Audible copy of a print book reads
  "Print+Audio"), `Copies` (1 plus the second physical copies on record:
  acquisitions.copy_no > 1, migration 034) and `Id`; the Series rows carry
  `Audio` (owned books in the series with an audio copy); Valuation carries
  `ExtraCopies`. The Overview shows Owned by format in exclusive buckets
  (print only · print + digital · audio only · ebook only — a book counts
  once) and the By Type table an "Also audio" column. Rooms has a Digital
  room for audiobooks and ebooks (media Audio/eBook → Digital, in
  room_rules.py and assignRoom; no spines). Library Growth's live owned
  figure counts physical copies: owned books plus second copies; a digital
  copy of a print book adds nothing, and the history rows keep the numbers
  they were kept with. Copies come only from rows that say so — 723 of
  John's books carry two snapshot acquisition rows for one copy, so the
  acquisitions table is never counted raw.

## Library Growth's years (2026-12-07)

John: "The buying metrics aren't counting 2026 accurately. It still says
snapshot".

**The cause.** Library Growth's 2026 row was a frozen copy of the old Book
Buying sheet, taken when the sheet was imported earlier in 2026, and nothing
had updated it since. It showed +66 bought and +35 read. The tiles read that
row as "Bought last year".

**Now:**
- **2025 and earlier** come from the hand-kept ledger (`growth_metrics`),
  unchanged.
- **2026 on** jerry computes every year from the register:
  `publish.growth_rows`, John's register, as the ledger was.
  - **Totals** (tracked, read, owned) are the year's end: the first nightly
    `library_snapshots` row of the next year. For the year in progress they
    are live.
  - **Bought** is the year's purchases as Buy This Year lists them:
    acquisitions dated that year, source sheet or inbox.
  - **Read** is the year's reads as This Year lists them.
  - **New tracked** is the register's growth over the year.

  A year closes itself on Jan 1. The `growth_metrics` 2026 row is no longer
  read.
- **The dashboard** counts the year in progress in the reader's view
  (`renderLibGrowth`):
  - the live totals;
  - Bought from the Buy This Year feed (`BUY_FEED_YEAR`);
  - Read from `ydFor(year)`;
  - New tracked as the live total minus the count the year started from
    (below: every view since the same day).

  The row reads "2026 (so far)". The three tiles are "Bought / Read / New
  tracked in 2026" with last year's figures beside them.

On 2026-12-07 this made 2026: 210 bought, 70 read and +396 new tracked
(3,076 tracked, 2,490 owned, 1,237 read). The frozen copy had said 66, 35 and
69.

### New tracked in every view (2026-12-07)

John: "the tracking year over year still says 2026 so far, and there's no
data in the tracking increase which we should easily be able to pull". New
tracked had shown only in Com's view; Both (the default) and Shereen's view
said "—", and the bar chart had no 2026 Planned bar there.

- **Shereen's rows.** She has no hand-kept ledger, so jerry publishes her
  years from the register: `publish.reader_growth_rows`, tab
  `bookdb|Growth Readers` (Year | Owner | Planned | Read | Owned | YoY
  Planned | YoY Read | YoY Bought | Since). Her years start with her first
  nightly count, 2026-08-02: 107 books, her sheet as imported. Her 2026 New
  tracked counts from that day, and `Since` says so. From 2027 each year
  counts from the year before, as John's do. Her view shows her own rows;
  it had shown none.
- **Both.** The count the house started 2026 with isn't known as one number,
  so `growthNew()` adds the two readers' growth and takes off the works you
  both have where either copy came into a register this year (`AddedOn`).
  Each of those was new to the house once at most. That is the same as
  Both's live total less Com's start + Shereen's start − the works in both
  at the start. The tile says "Com 396 + Shereen 320 − 45 you both have".
- **Both's Read in the year** had been Com's alone: on Library Growth, Both
  fell through to the hidden reader pill. It now counts both readers' reads,
  with a book you both read this year once (by title). Each reader's own
  count stays as kept.
- Tiles drop "2025: 0" when the reader has no year before. A row whose
  increase counts from a first count says so on hover.

On 2026-12-07 this made New tracked in 2026: Com +396, Shereen +320 (since
Aug 2) and Both +671 = 396 + 320 − 45. 45 of the 60 works you both have came
in this year through Shereen's Libib import.

## The new year rolls over by itself (2026-12-07)

John: "yes work it out". The year had been written as 2026 in a dozen places.
Each one now follows the calendar:
- **Dashboard.** `CUR_YEAR` comes from the clock. `YEARS` runs from 2021 to
  `CUR_YEAR`, and `BUY_FEED_YEAR` and `tyYear` follow it.
- **Overview headings.** "2026 — books read by month", the media breakdown
  and "focus series" are `.cur-yr` spans, filled in at load.
- **Reading History averages.** The current year's row divides by the months
  gone so far, with a one-month floor. It had been a fixed 4.5 (mid-May), so
  in December 2026 the averages ran about 2.5× high.
- **The "(ytd)" mark** follows the year.
- **Reading Metrics.** `parseMetrics` reads the year columns by their header
  ('Metric', '2027', '2026', …), not by position.
- **jerry.** `publish.YEARS` runs from 2021 to this year.
- **The plan.** (2026-12-13, John: "yes build the new year handoff".) On
  January 1 the new year's Plan page becomes Next up. `plan_handoff.py`
  (cron 00:05) moves that year's slotted books onto the end of Next up.
  Shapes with no book stay on the page as reminders. Details in
  docs/PLAN.md, "The New Year handoff".

**Rehearsed 2026-12-07** with both clocks set to 2027-01-02:
- jerry's publish made 41 tabs: the 2027 reading and buying tabs, a Metrics
  header 2027…2021, 2026 closed from the nightly count and 2027 begun.
  `check_bundle` passed.
- The dashboard showed:
  - Library Growth: "2027 (so far)", with tiles "Bought in 2027 · so far ·
    2026: 210";
  - Overview headings for 2027;
  - This Year on 2027, saying "no targets recorded" until 2027 targets
    exist;
  - Reading History with 2026 averaged over 12 months.
- With a bundle from before jerry's first 2027 publish, nothing shifted
  either: Metrics lined up by header, and 2027 showed "—".

**Still John's to do:** 2027 reading targets (`reading_targets`). The widget
copes without them: no target line.

## Coming back to the page keeps your place (2026-12-13)

John: "if I go to the page again after some time, even only a few minutes
it'll refresh and reset my location". On coming back to the foreground, the
page checks the published bundle (headers only, at most every 2 minutes);
the 2026-10-04 rule then reloaded whenever it was newer. jerry publishes a
minute or two after every change, so that was nearly every time. The tab
survived the reload (it is in the hash), but the scroll position, the Plan
year and anything typed did not.

Now (`freshAct` in index.html):
- **Away under half an hour** (`HOME_FRESH_MS`): no reload. A chip, bottom
  right, says "Newer data published · Refresh"; ✕ dismisses it.
- **Away half an hour or more:** it reloads by itself, unless a field holds
  something typed and not yet sent (`unsavedWork`). Then the chip shows
  instead.
- **Any reload it makes** (`reloadKeepingPlace`) saves the scroll position
  and the Plan year in sessionStorage for a minute. `restorePlace`, at the
  end of `init`, puts both back.

Harness: "Coming back to the page: a short absence offers Refresh, a long
one reloads, and a reload keeps the place".
