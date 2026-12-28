# Inbox event schema

The dashboard's **Log** view writes one JSON file per action to `inbox/` in the
inbox repo (configurable in the Log view's setup card; default
`basdhaweio/bookInbox`). jerry polls that directory, applies each event to
bookdb, moves the file to `inbox/processed/YYYY-MM/`, and re-exports
`data/bookdb.json` to the dashboards repo. The dashboard treats any file still
in `inbox/` as "pending".

## Envelope

Every event file:

```json
{
  "v": 1,
  "id": "mdl3k2-x9f2a",
  "at": "2026-07-27T01:23:45.678Z",
  "by": "butthead",
  "type": "finished",
  "bundle_generated_at": "2026-07-26T21:04:31.514777+00:00",
  "payload": { }
}
```

- `v` — schema version, currently 1. Reject unknown versions loudly.
- `id` — unique per event; used by the dashboard to reconcile its local
  optimistic copy with the inbox listing.
- `by` — `butthead` (Com) or `goblin` (Shereen). Decides whose reading log a
  `finished` event lands in.
- `bundle_generated_at` — the `generated_at` of the bundle the picker ran
  against. Book references carry the bundle's exact strings as of that export,
  so title matching should be **exact**; if a book ref doesn't match exactly
  (e.g. renamed since that export), park the event as a proposal rather than
  fuzzy-matching.

## Book reference

Events about an existing book carry the bundle's exact strings:

```json
"book": {
  "title": "The Way of Kings",
  "series": "Stormlight Archives",
  "seq": "1",
  "author": "Sanderson, Brandon",
  "media": "Print",
  "owner": "butthead"
}
```

Match on `(title, series, owner)`; the rest is corroboration.

## Event types

### `finished`
Mark the book read and append to the reader's yearly log.
```json
{"book": {…}, "date": "2026-07-26", "pages": 412}
```
`pages` may be null. `by` picks the yearly log (Com's Metrics sheet vs
Shereen's). Idempotency: skip if that (title, date) pair is already logged.

### `acquired`
Mark the book owned.
```json
{"book": {…}, "date": "2026-07-26", "source": "The Broken Binding"}
```
May arrive for an already-owned book (new copy/format) — apply your own rule;
the UI warns before sending. `source` is the shop the copy came from (the
acquisition's `source_store`, NOT the publisher) — optional, vetted against
the `source` vocabulary client-side. Acquiring also clears the book's `need`
flag: the hunt is over.

**Omnibus** (docs/OMNIBUS.md): when the acquired object is one volume
containing several works, add `omnibus_title` (the edition on the spine) and
`contains` (all works in the volume, in order — strings with optional
trailing ` #seq`; listing the anchor book itself is fine and fixes its
position):
```json
{"book": {…The Crown Conspiracy…}, "date": "2026-09-15",
 "source": "The Broken Binding", "omnibus_title": "Theft of Swords",
 "contains": ["The Crown Conspiracy #1", "Avempartha #2"]}
```
The consumer records one `copies` row, links the anchor, and runs every
other listed work through the same owned+dated-acquisition logic (exact
title match per owner; misses park as `add_book_from_inbox` proposals
carrying the copy id, so approving them completes the copy's contents).

**Edition** (docs/OMNIBUS.md, Editions): a single-work object — a hardback
of a book already owned in paperback, a special edition — rides the same
event as an `edition` object. `format` or `edition` (the edition's name)
is required; `replaces: true` retires the book's newest still-active
single-work copy (sold, donated, swapped out) and points it at the new one:
```json
{"book": {…}, "date": "2026-09-16", "source": "The Broken Binding",
 "edition": {"format": "Special Edition", "edition": "Broken Binding",
             "publisher": "Orbit", "replaces": true, "notes": "signed"}}
```
Counts stay work-denominated — the book is still one book; the copies
layer just knows one more object. `add_book` accepts the same `edition`
object (without `replaces`) for a new work that arrives as a specific
edition; the copy is recorded alongside the work on approval.

An edition of a book already owned is a further PHYSICAL copy (2026-12-13,
John: "a special edition of a book you already own is always counted as an
extra copy and never changes the date you first got the book"). Its
acquisition takes the next `copy_no`, and never less than 2, even when the
first copy was never itemized. A book from the sheets often has no
acquisition row (220 of John's 2,353 owned print books), which is how the
Dungeon Crawler Carl Deluxe would have become copy #1.

- A swap (`replaces: true`) takes the old copy's place, so it stays at 1
  and adds no copy.
- A print edition of a book owned only as Audio or eBook is the first
  physical copy, so it is #1.
- In every case, the book's first-acquired date moves only when the edition
  is certainly earlier: before the known day, or in an earlier year than a
  first acquisition known only by its year.

`isbn` (optional, 2026-11-04, migration 036): the scanned ISBN of the
edition in hand — sent by the scan card's **📚 New edition** button
(John: "it found one I own (I bought a new version) but need to have a way
to add a new edition at the bottom there"). Digits/X only, 10 or 13 long,
else dropped; stored on `copies.isbn`, exported in the Copies tab's ISBN
column and folded into the ISBNs tab (after the work's own ISBNs, so it
never becomes the cover ISBN). The next scan of that edition says "in the
register — your Hardcover · Deluxe copy".

**First acquisition wins (John, 2026-10-01).** Every path that marks a book
owned — Got it, an order line arriving, an omnibus arrival, the legacy order
path — goes through `mark_owned`: the book's `acquired_on` is its *first*
acquisition. A second copy arriving later adds its own `acquisitions` row and
copy but never moves the book's date; an earlier acquisition recorded later
does move it back. Date corrections via `book_update` `set.acquired_on`
still set it outright.

That holds when the first acquisition is known only by its year (2026-11-16,
`FIRST_ACQ_MOVES`). Liveship Traders copies from 2024, with no day, stay
2024 when an Illumicrate copy #2 comes in 2026. A day in the same year fills
the day in. Before this fix, `LEAST()` skipped the missing day, so a later
copy took over the date. That hit six books in Oct–Nov 2026: the Licanius
trilogy, Temptation of Elminster, Siege of Darkness and Starless Night.
`fix_1116_later_copy_dates.py` put them back.

### `copy_let_go`
Retire a physical copy — sold, donated, swapped out — without touching the
work's owned status (that stays John-asserted through `acquired`).
```json
{"copy_id": 41, "date": "2026-09-16", "reason": "donated"}
```
`copy_id` is the Copies tab's Id; the copy must belong to `by`. Already-
retired copies are a no-op.

### `email_forward`
A newsletter forwarded raw by the Gmail Apps Script in `tools/bn_forwarder.gs`
(Book Notification's weekly digest). Stored verbatim in `email_forwards`
(unique on `message_id`); a separate parser job turns rows into the Book
Club feed and proposals — nothing is interpreted at intake.
```json
{"from": "Book Notification <…@booknotification.com>", "subject": "…",
 "date": "2026-09-08T12:00:00.000Z", "message_id": "18f…",
 "html": "<html>…</html>", "text": "…"}
```

`meta_add` also accepts kind `bn_author`: an author John follows on Book
Notification, recorded from the Book Club tab's "Authors to follow" list so
the dashboard can keep that list reconciled against the register.

### `add_book`
A book not in the catalog. Create as a **proposal** (existing bookdb review
flow), not a direct catalog insert.
```json
{"title": "…", "series": "", "seq": "", "author": "…", "media": "Print",
 "genre": "Fantasy", "sub_genre": "", "universe": "", "publisher": "",
 "pub_date": "", "need": false,
 "notes": "", "owner": "goblin", "owned": true, "read": false,
 "acquired_on": "2026-08-03", "read_on": "", "source_store": "Tombolo"}
```
Empty `series` means standalone. `acquired_on`/`read_on` are optional ISO
dates; when the approved proposal is applied they create the matching
acquisition/read events alongside the book, dated. Blank `media` defaults
to **Print** at apply time (John, 2026-09-12: "it's print unless it's a
comic or manga") — set it explicitly for anything that isn't. `source_store` is the
shop the copy came from (never the publisher); it rides the acquisition,
which is created when a date OR a shop is present — a shop with no date
records an undated acquisition (year NULL) rather than dropping the
provenance.

`universe` was accepted by the form but silently dropped when the approved
proposal was applied; since the collecting migration it decides whether a book
reaches the Collecting section, so it is now resolved (and created if new)
just like `series`.

Optional `direct` and `queue` (booleans, 2026-12-06): the Home search's
**＋ Track** sends `direct: true`. John: "adding it immediately is fine
as long as I can edit the details easily later". jerry still creates the
book through an add proposal, but approves it at once, the way an order
line's book is approved. The inbox runner's apply_fixes creates the book
in the same cycle, and ✎ edits it afterwards. If the reader's register
already has a book with that title (letters and digits only, case
ignored, the test apply_fixes uses to skip duplicates), the proposal is
left open on Proposed for John instead. `queue: true`
(**＋ Track + Next up**) puts the new book at the end of its reader's
Next up once it exists. A book added as read is never queued.

A direct add is filled in like a suggestion (2026-12-11, John: "fix the
home search adds"). Before apply_fixes creates it, the inbox runner runs
`hydrate_proposals.py --direct`, which does three things:
- **Takes over a matching suggestion.** If a suggestion of the same book is
  open (same reader and title, author with the same surname), its blank
  fields go onto the add. A bare year gives way to a full date in that
  year. That suggestion is then dropped as already added.
- **Fills the date and series.** A blank date comes from Open Library or
  Google Books. A Wikidata series goes on only if it is already a series
  in the register.
- **Fills the genre, in this order.** The series' genre, if the register
  has that series and its books agree on one. Then a specific Open Library
  or Google Books subject. Then the author's usual genre (two thirds of
  their books or more), but only when the book has no series or names one
  already in the register. Last of all, Google Books' bare "Fiction".

Before this, an add made from the Home search skipped the fill-in: the
fill-in only read open suggestions, and the add was created in the same
cycle. The Wednesday scan's suggestion of the same book stayed on
Proposed.

Optional `isbn` (10 or 13 digits, hyphens tolerated): set by the Log view's
ISBN lookup/barcode scan — the edition actually in hand. On approval it is
written to `book_meta` (source `inbox`, confidence high), which makes the
new book cover-capable and directly scannable from the next publish on.
The nightly hydrator also stashes a Google Books ISBN into payloads it
touches, so Proposed cards can show covers.

`author` is free text as typed — the entry forms hint natural order
("Sophie Jordan"), not the catalog's "Last, First". Normalize to catalog
convention during proposal review; the form does not auto-invert because
that mangles names like "Ursula K. Le Guin" or "SenLinYu".

**Omnibus** (docs/OMNIBUS.md): `omnibus: true` flips the payload's meaning —
`title` becomes the EDITION title (never a register row) and `contains`
lists the works, one entry each (optional trailing ` #seq`). Shared fields
(series/author/genre/media/universe/…) apply to every contained work. On
approval, each work is created — or linked when a same-owner title already
exists — with owned/read and dated events applied per work, and the copy +
contents recorded. `copy_id`/`copy_position` appear only on jerry-parked
proposals from an omnibus Got-it or arrival; clients never send them.

An omnibus add may carry `edition` (`{format, edition, publisher, notes}`,
2026-12-07): the copy row takes its format and edition name ("Deluxe
edition" · "Deluxe Edition", the vocabulary of the deluxes already on the
shelf) instead of the media, and `isbn` becomes the copy's ISBN. The edition
notice's **Got it** sends both, with `direct: true` and `via: "an edition
notice"`, which only changes the wording of the proposal's notes ("Tracked
from an edition notice …"; without `via` they say the Home search).

### `book_update`
Edit register fields on an existing book — the Log view's ✎ action. Same
`book` reference as `finished`/`acquired`; `set` carries only changed fields.
```json
{"book": {…}, "set": {"genre": "Fantasy", "publisher": "Tor", "series": "…"}}
```
Allowed keys: `title, series, seq, author, genre, sub_genre, media, universe,
publisher, pub_date, need, notes, read_on, acquired_on`. `series`/`universe`
are names — resolved to rows, created if new; blank clears them.
`read_on`/`acquired_on` are ISO date corrections: they set the book's date
(+year, src) and, when the book has exactly one matching event row, sync that
row too — with several rows none are touched and the result note says so.
Status (`owned`/`read`) is NOT settable here — that flows through
`finished`/`acquired` so the event feeds stay truthful. A retitle that
collides with an existing book's title parks as a proposal instead of
applying (duplicate guard).

**`pub_date`** — publication date, kept at whatever precision the source
actually had: `YYYY`, `YYYY-MM`, or `YYYY-MM-DD`. Input is normalized, so
`July 1990`, `1990-07`, and `2010-May-14` all work; a year-only source stays
year-only rather than gaining an invented month. Anything unparseable is
rejected with an error rather than guessed at. Distinct from the enrichment
`publish_date` in `book_meta`, which is a third party's claim about the same
book.

**`need`** — an explicit boolean, and the one flag that IS settable here while
`owned`/`read` are not. It is a want, not a status: no event feed records
"started needing this", so `book_update` is its only editing path. It has to
stay distinguishable from "not owned" — a book tracked but not being hunted
for has `need: false`, and inferring one from the other would erase exactly
the difference the collecting checklists depend on. Accepts JSON booleans and
the sheets' own vocabulary (`x`, `yes`, `1`).
*2026-12-14:* the dashboard no longer sends `need`, and no longer reads the
stored flag. Needed is now tracked and not owned (John: "if it's tracked
and I don't own it then I need it"); see docs/COLLECTING-MIGRATION.md.
jerry still accepts the key.

### `order_new` / `order_update` — omnibus contents
A Book Mail order may declare its contained works up front: `contains` on
`order_new` (list of titles, optional trailing ` #seq`), stored on the order
and editable later via `order_update` `set.contains` (newline-separated).
The number may also go in front (`1 - The Crown Conspiracy`, `2. Avempartha`).
Either way jerry stores `Title #seq`, one per line (docs/OMNIBUS.md, "How a
contents line may be written"). Declaring contents withdraws any add
proposal still waiting for the volume's own title: a collection is never a
register row.
When such an order is marked arrived, the arrival records the copy (titled
by the order's Books field) and marks each declared work owned with a dated
acquisition — no itemize proposal needed; only titles that fail exact match
park as proposals. Multi-book orders WITHOUT declared contents keep the old
behavior: an itemize proposal, never a guess.
The copy takes its format, edition name and ISBN from the order's line when
the line names them (`edition`, `edition_format`, `isbn`, 2026-12-07): the
edition notice's **Pre-order** sends its edition as the one line, with no
series or number so it never links to a register volume, and the volumes
John names as `contains`. One declared work is enough (Spawn Origins Deluxe
9 holds only Vol 17); the order form's own two-work minimum is a typo guard
for a hand-typed omnibus.

### `proposal_decide`
Add/Drop from the Proposed tab. Sets `approved` on the `fix_proposals` row;
execution happens via `apply_fixes.py`, which the inbox runner invokes right
after events apply, so an Add lands in the register within the same cycle.
```json
{"id": 3312, "kind": "add_book_from_inbox", "target": "Blacktongue / The Daughters' War", "decision": "approve"}
```
`decision` is `approve` | `reject`. `target` is echoed from the bundle and
must still match the row — a proposal that changed since the bundle was
published is skipped for re-review rather than decided blind. Already-decided
or archived proposals are no-ops.

An `edition_coming` proposal (an edition notice, 2026-12-07; jerry
`jobs/editions.py`, docs/OMNIBUS.md) is approved by the notice's Pre-order or
Got it right after their own `order_new` / `add_book` event; apply_fixes then
only closes it. A reject is its Drop, and sticks.

An approve may carry an optional `set` — the Proposed tab's ✎ action — so
the reviewer can adjust values in the same tap that accepts them:
```json
{"id": 3415, "kind": "add_book_from_inbox",
 "target": "- / Song of Silver, Flame Like Night", "decision": "approve",
 "set": {"author": "Zhao, Amelie Wen", "series": "Song of the Last Kingdom",
         "seq": "1", "genre": "Fantasy, Young Adult"}}
```
Allowed keys are `book_update`'s: `title, series, seq, author, genre,
sub_genre, media, universe, publisher, notes, read_on, acquired_on,
pub_date, need, room`. (`room` is the shelf location — one of the eight
Rooms-tab names; rule-filled on 2026-09-13, and ✎ is how a book that
moved house gets its new room.) The
`target` guard is evaluated against the **unedited** proposal row first; the
consumer then merges `set` into the proposal's payload before marking it
`approved`, so `apply_fixes.py` runs unchanged and the add lands with the
adjusted values. `series`/`universe` are names — resolved to rows, created
if new; blank clears; the UI snaps vocab fields (`genre, sub_genre, media,
publisher`) to canonical casing before sending. `set` on a `reject` is ignored.

`owned` and `read` (booleans) are allowed too since 2026-11-04 — they set
the status of the book the proposal WILL create, not of a register book
(`book_update` still refuses them; a register book's status moves only
through `acquired`/`finished`). The scan card sends them: an ISBN that an
upcoming-scan proposal carries shows that proposal, and **📦 Got it** is
```json
{"id": 6702, "kind": "add_book_from_inbox", "target": "Black Company: A Pitiless Rain / They Cry",
 "decision": "approve", "set": {"owned": true, "acquired_on": "2026-11-04"}}
```
so the book lands owned with its acquisition dated (apply_fixes records the
acquisition from `acquired_on`).

`decision: "edit"` (the ✎'s **Save without adding**) merges `set` into the
payload and LEAVES THE PROPOSAL OPEN — same key rules, note-tagged
`[EDITED …]`; a later plain approve applies the saved values. An `edit`
with no `set` is a no-op. Since 2026-12-11 the Proposed card also sends an
`edit` when one value is tapped and saved in place (Series with its
number, Out, Publisher, Genre or the author), carrying just that value:
```json
{"id": 8397, "kind": "add_book_from_inbox", "target": "- / Rising Thunder",
 "decision": "edit", "set": {"genre": "Fantasy"}}
```

**The Proposed card (2026-12-11)**, John: "it's really hard to see the
author, series, publish date, etc".

What a suggestion card shows:
- **The book.** The title, then "by" and the author on its own line.
- **Labelled rows.** Series, Out, Publisher and Genre, each on its own row,
  wrapping rather than cut off.
- **Guesses, marked:**
  - "number assumed": the scan's `assumed: next after` note, while the
    number is still the scan's.
  - "new series": the reader's register has no such series.
  - "#N is …": the register already gives that number to another book.
  - Where a filled-in genre came from: "from the series", "from the
    author's other books" or "from Google Books", read from the note's
    `[hydrated|precedent|filled …]` tags while the genre is still the
    payload's.
- **Blanks** ask to be set.
- **One source line**, such as "Weekly scan · Dec 9" or "Book Notification
  · Sep 15". "details" shows the full note, with its bracketed tags as a
  short history.
- **The cover**, top right, only when there is an ISBN. Titles line up
  either way.

On top of the list:
- **Filters:** Coming soon (later than today, or TBA), Out now, Next in a
  series (a series the reader's register has) and New to you.
- **Sort:** release date (coming soonest first, then out newest first, then
  undated), newest suggestion, or author. The sort is kept on the device.

Edition notices and Track-series misses keep their own cards. A miss sorts
first.
Consumers predating this field silently apply the add unedited — update
jerry before relying on ✎; a plain approve (no `set`) is byte-compatible
with the old shape.

### `track_series`
Start tracking a whole series — the Books tab's 🔍 action, and the Home
search's **📚 A series? Find every book in “…”** (2026-12-27). John: "I tried
to search for a new series and it got the book but not the series". No
source had said which series Land of the Living and the Dead belongs to, and
a direct add only takes a Wikidata series the register already has, so it went
in as a standalone. The Home form takes the words typed as the series, title
cased, and the author most of the listings share. It sends the request for
the reader picked under Both.

The Home search also keeps the books a source matched by a series' name even
when their titles don't hold the words. Apple Books answers "gael song" with
all three Gael Song books. Two unrelated titles happened to hold "gael" and
"song", and the rule that a listing must hold every word typed had dropped
the series. Such listings are kept when two or more share an author, and
marked "the source matched it to …". Their series stays blank (Apple's list
held the author's other series too), and the ＋ Track form says how to name
it.
```json
{"series": "Gods of the Ragnarok Era", "author": "Matt Larkin"}
```
PROPOSALS only, never register writes: jerry looks the series up on
Wikidata (an entity roster with ordinals = confident, ordered proposals)
and falls back to a Google Books author sweep (unordered CANDIDATES —
each proposal's note says so; Drop the noise, set seq via ✎ on approval).
Titles already in the register are skipped; everything proposes as
owned=false; the hydrator fills pub_date/genre in the same cycle. `author`
is optional but strongly recommended — it filters both lookups.

2026-10-18 (Dorohedoro picked up the anime's two seasons): the Wikidata
roster keeps written works only — parts that are audiovisual works or video
games are dropped. The proposals' `media` comes from what Wikidata calls
the series ("Japanese manga series" → Manga, comics / graphic novels →
Comics; otherwise blank, which the add path reads as Print), or from an
optional `media` in the payload. When Wikidata has nothing and the Google
Books sweep comes back empty with any failed lookup, the event is an
outage, not "nothing found": it stays in `inbox/` (still shown as queued)
and retries on each poll, going to `inbox/failed` after 3 days.

2026-10-20 (John: "I've searched a couple track series today but nothing
seems to come up in proposed" — both had found nothing, and a miss only
reached jerry's log):
- **A miss opens a card.** A search that finds nothing opens a
  `track_series_miss` proposal (target = the series; payload
  `{"series", "author", "owner"}`) that the Proposed tab shows as
  "🔍 Nothing found" with **Paste titles** and **Dismiss** (a Drop). One
  card per series + author: a replay or a repeat search refreshes it. An
  outage that outlasts the 3 days opens the same card on its way to
  `inbox/failed`. Before any miss, jerry asks Google Books for a book it
  always has (The Hobbit's ISBN): Google answered empty 200s that day, and
  an empty answer during an outage must retry, not report a miss.
- **No author → jerry finds one.** With `author` blank and no Wikidata
  roster, the author is the one at least two-thirds of the Google Books
  listings naming the series agree on, and the sweep runs with it (the
  proposals' note says so). The Track form asks before sending a blank
  author. A generic tail is ignored when matching listings
  ("Shadowbinder's Trilogy" names "The Shadowbinders").
- **Pasted titles.** On a miss card John pastes a list (a whole copied
  Goodreads series page, or one title per line with an optional number);
  the dashboard parses and previews it, then sends
  ```json
  {"series": "Shadowbinders", "author": "Andrew Watson", "miss_id": 6301,
   "titles": [{"title": "Silence Is Silver", "seq": "0.5"},
              {"title": "Harbinger of Justice", "seq": "1"}]}
  ```
  `titles` is the roster itself (no lookup; up to 60; `seq` a number or
  blank). **Search again** sends just `series`/`author`/`miss_id`.
  `miss_id` names the card the event answers: it is closed (approved=false,
  an ANSWERED note) once the event proposes something, so the archive takes
  it off the Proposed tab.
- **Novellas shelve as they are proposed** (jerry-bookdb docs/SHELVING.md):
  a decimal number (#0.5, #1.5) or a listing calling itself a novella or
  short story goes to the sibling `<series> Novellas` / `<series> Short
  Stories` (or the series' existing sibling, historic names included) and
  keeps its decimal; a lone side book with no sibling yet stays in the main
  series. The note says which, and ✎ moves one back if it is an official
  installment.

### `sync_request`
Ask jerry to pull an external source now. Results arrive as PROPOSALS on the
Proposed tab — a sync never writes the register directly (Goodreads burned it
once; the 2026-07-24 rule stands) — with two standing exceptions John granted
later: **auto-borrow** (2026-10-01, see `goodreads_link` below) and
**Goodreads finishes** (2026-10-04): a read-shelf item that the matcher pins
to exactly one *unread* register book of the shelf's owner is logged
directly — a `reads` row with `source = 'goodreads'`, the book marked read
with Goodreads' finish date, or the shelving year alone when Goodreads gave
no day — and the Goodreads spelling becomes a title alias. Ambiguous or
unknown titles still propose (`add_book_from_inbox`); a collection on the
copies layer is left for hand review. Before this the sync matched by exact
title only and skipped undated items, so finishes never reached This Year.

Numbered volumes (2026-10-19, Kaiju No 8 Vol 15 arrived on Reading now as
"怪獣8号 15 [Kaijū 8-gō 15]" and showed as not in the register): the
matcher's last rung reads the volume number. When other volumes of a series
were already linked under the same spelling ("怪獣8号 12 …" is an alias of
Kaiju No 8 Vol 12), the shelf title's number is swapped into that register
title shape and looked up in the same series. The siblings must agree on
one shape and exactly one book must carry the result, or nothing matches.
That linked Kaiju No 8 Vol 16 and Spy x Family Vol 16 on the to-read shelf.
```json
{"source": "goodreads"}
```
`source` is `goodreads` | `libib` | `boxes` | `upcoming` | `all`. `boxes`
(2026-09-23) re-reads the Book Boxes tab of Shereen's sheet into
`book_boxes` (`sync_book_boxes.py`; also nightly at 02:25) — her system of
record for subscription boxes; the dashboard treats rows marked Ordered and
not yet Received as her open orders (TBR chips, Coming Up, Log › Orders).
Rows the Log view created or edited keep their app values. Goodreads needs the
My Books RSS URL (shelf=read, with `key=`) in `jobs/.goodreads_rss` on jerry
(Shereen's in `jobs/.goodreads_rss_goblin`; each file is optional and every
row and proposal is scoped to its owner); it also runs nightly at 02:20.
Libib has no API — its "sync" is the dashboard's Import Libib CSV button,
which diffs a fresh export client-side and queues new titles as `add_book`
events. `upcoming` (2026-09-23) runs `scan_upcoming.py` — Google Books
newest-first per author of every series with a book read, plus Wikidata
series rosters with ordinals and dates — and parks the finds as
`add_book_from_inbox` proposals (owned false, pub_date when known); it is
slow (minutes) so it never rides along with `all`. Optional `owner`
(`butthead` | `goblin` | `all`, default `all`). It also runs weekly
(Wednesday 04:30, `install_scan_cron.sh`).

### `read_update` (2026-10-04, extended 2026-10-07)
One read event's own facts: `media`, how the book was read that time
(`reads.media_read`), which can differ from the register's media — Women of
Troy owned in print, read as audio — and `read_on`, the day the read
finished (`reads.finished_on` and `read_year`; the register row's own
read_on follows when it was that read's day). Every cell of the Reading ›
This Year table is tappable and sends this (title and genre go through
`book_update`); a change shows as pending until the next bundle.
```json
{"read_id": 4312,
 "book": {"title": "The Women of Troy", "series": "Women of Troy", "owner": "butthead"},
 "date": "2026-08-18", "year": 2026, "set": {"media": "Audio", "read_on": "2026-08-19"}}
```
`read_id` (the year tab's ReadId column) picks the read outright and must
be this reader's; without it `book` is the usual exact reference and `date`
(YYYY-MM-DD) or `year` picks the read when the reader has several of that
book — one must match or the event parks. `media` is canonicalised (`audio`
→ `Audio`) and must be one of Print, eBook, Audio, Manga, Graphic Novel,
Comics, Short Stories; `read_on` is YYYY-MM-DD.

### `acquisition_update` (2026-10-07)
One acquisition's own facts — `acquired_on` and `source_store` (the shop) on
the `acquisitions` row. The Buying › This Year table's Date and Source cells
send this (title, author, genre and format go through `book_update`). The
book's own acquired_on then follows the first-acquisition rule: the
earliest of its acquisitions. If the book was first acquired in an earlier
year with no day, it keeps that year (2026-11-16).
```json
{"acq_id": 5497,
 "book": {"title": "Vinland Saga Vol 13", "series": "Vinland Saga", "owner": "butthead"},
 "date": "2025-08-13", "set": {"acquired_on": "2025-08-20", "source_store": "Tombolo"}}
```
`acq_id` (the year tab's AcqId column) picks the row and must be this
reader's; without it `book` + `date` must name exactly one acquisition.
`source_store` blank clears the shop. `format` (2026-10-08) is the edition
that came home — one of the media (Print, eBook, Audio, Manga, Graphic
Novel, Comics, Short Stories) or **Special Edition** for an omnibus or
deluxe copy; blank falls back to the book's media. The year tabs show
Format as that category, with the edition text (the old sheet's free-text
format, or an edition-naming title) in a Note column. Nothing else is
settable here.
`copy_no` (2026-10-08, migration 034): 2 or more marks this acquisition as a further PHYSICAL copy of the same book — Library Growth's owned count and the replacement estimate count physical copies (John: "multiple physical copies should count"); 1 is the only copy. A snapshot echo is never a copy, and a digital copy (Audio, eBook) of a print book stays at 1: the bundle's per-book Formats column ("Print+Audio") carries it instead. An edition of a book already owned gets 2 or more even when the first copy has no acquisition row, and a swap stays at 1 (2026-12-13, see Edition above).

### `goodreads_link`
A hand match for a currently-reading shelf row the sync could not place —
the TBR card's "It's in the register as…" action (2026-09-23, migration 026).
`gr_book_id` is the Goodreads book id from the `bookdb|Goodreads` tab's
`GrId` column; `book` is the usual exact reference (or `copy_id` for a
collection on the copies layer). jerry stores it in `goodreads_links`, updates
the shelf row at once, and consults the table before its own title/ISBN
ladder on every later sync, so the match survives re-syncs.
```json
{"gr_book_id": "230170279", "gr_title": "Bedside Companion to Folklore & Magic",
 "book": {"title": "Bedside Companion to Folklore and Magic", "series": "", "owner": "butthead"}}
{"gr_book_id": "230170279", "action": "unlink"}
```
`action` is `link` (default) or `unlink`. `gr_title` is display-only.

**Title aliases (migration 031, 2026-10-01).** A hand link also records the
Goodreads title (without its `(Series, #n)` suffix) as an alias of the
register book in `book_titles`; the nightly matcher tries aliases before its
title ladder and the dashboard's Reading-now matching, household lookup and
Books search use them (`bookdb|Book Titles`: Title | Alias | Owner | Kind).

**Auto-borrow (John's standing rule, 2026-10-01).** A currently-reading
shelf item that is not in the reader's register but IS an owned book in the
other reader's register gets the reader their own tracked-not-owned row —
what the TBR's "＋ Borrow it" button did by hand — via an already-approved
`add_book_from_inbox` proposal (`recommend = 'auto-borrow'`, note names the
copy's owner) that `apply_fixes` creates with the normal series/universe/
author handling; the shelf item is linked to the new row at once. A Borrow
proposal that was ever dropped is never re-raised. The register models works
per person and physical copies separately, so this is the true record: she
read the work; the copy is his.

### `meta_add`
Add a value to a picklist vocabulary (the Metadata tab). Applies to
`meta_vocab` on jerry; the published bundle's `bookdb|Meta Vocab` tab is the
union of values in use and these additions, so a value exists in the
dropdowns before any row uses it.
```json
{"kind": "genre", "value": "Romantasy"}
```
`kind` is one of `genre, sub_genre, media, publisher, vendor, box`.
Duplicate adds are no-ops.

`pub_date` accepts `YYYY`, `YYYY-MM`, `YYYY-MM-DD`, month-name forms, and
`TBA` (2026-09-22: announced, no date — Doors of Stone, The Queens); the TBR
tab files TBA and far-off dates under Waiting for.

### Authors (phase 2, 2026-09-23)
`book_update` accepts `set.authors`, a list of people in credit order with
roles (`author`, `editor`, `artist`, `translator`, `illustrator`); jerry
rewrites the book's credits and regenerates the display string from them.
`set.author` (a string) still works: it is split the register's way into
credits. Send one or the other, not both.
```json
{"book": {"title": "Brona", "series": "First Druids of Shannara", "owner": "butthead"},
 "set": {"authors": [{"name": "Terry Brooks", "role": "author"},
                     {"name": "Delilah S. Dawson", "role": "author"}]}}
```

### `author_update` — people-level edits
```json
{"action": "merge", "from": "David Wong", "into": "Jason Pargin", "kind": "pseudonym"}
{"action": "rename", "name": "Justin Pargin", "new_name": "Jason Pargin"}
{"action": "alias", "name": "R.A. Salvatore", "alias": "RA Salvatore", "kind": "variant"}
```
`merge` folds one person into another: spellings become aliases of the
survivor, credits re-point (the printed name is kept as `credited_as`),
display strings regenerate. `kind` is `variant`, `inverted`, `initials`,
`typo`, or `pseudonym`. `rename` changes the canonical spelling and keeps
the old one as an alias. `alias` adds a spelling without merging anything.

### `plan_set` — a year's reading plan (migration 027)
Rough intentions for a year ("long hard sci-fi", "cozy fantasy novella"),
optionally pinned to a register book later; the Reading › Plan tab checks
them against the year's targets. `by` owns the slot.
```json
{"year": 2027, "action": "add", "key": "kmuhc1x2abcd",
 "set": {"label": "long, hard sci-fi", "media": "Print", "genre": "Scifi", "length": "long"}}
{"year": 2027, "action": "update", "id": 12,
 "set": {"book": {"title": "Blindsight", "series": "", "owner": "butthead"}, "done": true}}
{"year": 2027, "action": "update", "key": "kmuhc1x2abcd", "set": {"position": 2.5}}
{"year": 2027, "action": "remove", "id": 12}
```
`action` is `add` (position appends when absent), `update` or `remove`.
An `add` carries a `key` the dashboard mints (migration 028); `update` and
`remove` name the slot by the bundle's `Id` or by that `key`, so a slot made
a moment ago can be pinned, moved, ticked or dropped before jerry has
assigned it an id. The same `key` added twice is a no-op. `set` keys:
`label, media, genre, length (short|medium|long|doorstop), book (exact ref,
or blank to unpin), position, done, notes`. A slot needs a label or a book;
one made from a shelf card carries only the book and is named by it.

**The New Year handoff** (migration 041, 2026-12-13): a slot of the year
already under way that holds a book goes straight onto the end of Next up,
because that year's plan is Next up (`apply_inbox.handoff_plan`). The result
line says "'Title' onto Next up". A later year's slots wait for their
January 1, when `plan_handoff.py` (cron 00:05) moves them all. The bundle's
Plan tab carries `QueuedOn`, the day a slot was handed over; a handed-over
slot is never queued again. docs/PLAN.md has the rest.

### `theme_set` — a year's reading themes (migration 040, 2026-11-23)
A theme is a goal for one year — "6 nonfiction", "finish 3 series I've
started", "Hugo winners I own". Its `rule` says what counts; the dashboard
counts the year's reads against it (see docs/PLAN.md), so progress is never
sent — except `tally`, the hand count of a theme with no rule. `by` owns it.
```json
{"year": 2027, "action": "add", "key": "tmuhc1x2abcd",
 "set": {"label": "6 nonfiction", "rule": {"genre": "Nonfiction"}, "target": 6}}
{"year": 2027, "action": "update", "id": 4, "set": {"rule": {"series_goal": "finish"}, "target": 3}}
{"year": 2027, "action": "update", "key": "tmuhc1x2abcd", "set": {"tally": 2}}
{"year": 2027, "action": "remove", "id": 4}
```
Same shape as `plan_set`: `add` mints a `key` (the same key twice is a
no-op), `update` / `remove` name the theme by `id` or `key`, an unknown one
parks an `inbox_unmatched` proposal. `set` keys: `label` (required on add,
never blank), `rule`, `target` (blank or 0 = no number), `tally`, `notes`,
`position`, `year` (moves it). `rule` is an object of these keys only —
anything else is refused:
`genre, media, series, author, universe, award` (text) ·
`length` (short|medium|long|doorstop) · `series_goal` (finish|start) ·
`won, owned, shared, new_author` (true; false drops out) ·
`shelf_years` (1–100) · `before, after` (publication years).
`{}` or `""` = counted by hand. Stored as canonical JSON.

### `idea_set` — the ideas inbox (migration 040, 2026-11-23)
An idea is a line with no year — the Keep list. It stays open until it is
used; `used` says what it became (`theme 2027`, `slot 2027`, `next up`,
`done`), setting it stamps `used_on` with the event's day, blank reopens it.
```json
{"action": "add", "key": "imuhc1x2abcd", "set": {"text": "more nonfiction", "position": 12}}
{"action": "update", "key": "imuhc1x2abcd", "set": {"used": "theme 2027"}}
{"action": "update", "id": 7, "set": {"text": "6 nonfiction", "notes": "from Keep"}}
{"action": "remove", "id": 7}
```
`set` keys: `text` (required on add, never blank), `notes`, `used`,
`position` (appends when absent). Keys and ids as `theme_set`.

### `reading_set` — Reading now, kept by the dashboard (2026-11-15)

John: "trying to move my TBR to 'Now Reading' since we can't use Goodreads ...
there's no button to be 'reading now'". Goodreads' shelf feeds have answered
404 since late October, so the currently-reading mirror froze. The dashboard
now starts and puts down books itself, in `reading_now` (migration 039,
bundle tab `bookdb|Reading Now`). Home and the TBR tab show these rows beside
any Goodreads ones.

```json
{"book": {"title": "Persepolis Rising", "series": "Expanse", "owner": "butthead"},
 "action": "start", "date": "2026-11-15"}
```

- **`start`** opens a row from `date` (default today), one per reader and
  book. Starting it again only moves the date.
- **`stop`** puts the book down without marking it read. The open row closes
  as `stopped`. The book's rows on the Goodreads currently-reading mirror are
  deleted too. For a Goodreads row with no register book, `gr_book_id` names
  it (`book` then carries only the title and owner).
- **A `finished` event** closes the book's open row as `finished`.

The dashboard sends `start` three ways: the ▶ Reading button on TBR cards
(with a start date), a Next up card dropped on the Reading now shelf (today),
and Log › Books › ▶ Reading. It sends `stop` from Not reading on TBR cards
and on Home's book sheet.

### `queue_set` — the hand-picked TBR ("Next up")
One register book in, out, or moved within the reader's own queue
(`reading_queue`, migration 023). `position` is a float the dashboard
computes between the neighbours it can see; an `add` without one appends.
A `finished` event on the book removes it from the queue.
```json
{"book": {"title": "Persepolis Rising", "series": "Expanse", "owner": "butthead"},
 "action": "move", "position": 2.5}
```
`action` is `add`, `move`, or `remove`.

### `order_new`
Two shapes, discriminated by `list`.

`list: "bookmail"` — Com's model: one row per order, appended to Book Mail
Orders (`by` is `butthead`; the Buying tab reads **Book Orders** since
2026-10-06 — the list name and the bundle tab keep theirs):
```json
{"list": "bookmail", "date": "2026-07-26", "order": "#TBBSUB123456",
 "books": "The Sun Eater 1-3", "series": "Sun Eater",
 "author": "Christopher Ruocchio", "count": 3, "type": "One-Time", "paid": "Paid",
 "store": "The Broken Binding"}
```
`store` (optional, migration 020) names the shop. Blank + a `#TBB…` order
number derives The Broken Binding; the Book Club flyer's order form logs one
`bookmail` order per checked title with `store: "Tombolo"` and no order
number. The store rides onto the acquisition when the order arrives and is
updatable via `order_update` `set.store`.

**Lines (migration 029, 2026-09-30).** The book is the unit that ships and
arrives; the order is the receipt that groups them. Orders from Tombolo or
Barnes & Noble may have no order number and no tracking, and every shop ships
lines separately, so the dashboard's Book Mail form now sends `lines` and the
order-level fields are derived from them:
```json
{"list": "bookmail", "date": "2026-09-30", "order": "", "store": "Tombolo",
 "type": "One-Time", "sub": "", "paid": "Paid", "status": "ordered",
 "books": "Ashes of Man; Sun Eater #7",
 "lines": [{"title": "Ashes of Man", "author": "Ruocchio, Christopher", "series": "", "seq": "", "qty": 1, "eta": "2026-11-03", "price": "24.99"},
           {"title": "", "series": "Sun Eater", "seq": "7", "qty": 1, "eta": "", "price": ""}]}
```
Each line names a book by exact `title`, or by `series` + `seq` (the form
expands a title typed as `Series 4-6` into one line per volume). `author`
(migration 030; tells same-titled register books apart and rides onto the
add proposal when an unknown title arrives), `qty`, `eta` (release or
expected date, ISO) and `price` are optional. An order-level `author` is
filled from the first line that names one when the payload sends none.
`status` is `ordered` (default: placed, not shipped), `shipped` (already on
its way — every line is marked shipped on `date`, with the optional
order-level `tracking`) or `arrived` (received — every line arrives on
`arrived_on` when given, else on `date`). `status:
"arrived"` is an in-store purchase: every line arrives on `date` at once.
`books` is optional — jerry summarises it from the lines (`lines_summary`)
and the dashboard sends the same text so pending chips key alike. `count` is
the sum of line quantities. Arrival of a line marks its register book owned
with a dated acquisition (exact match only), else parks an
`add_book_from_inbox` proposal carrying the acquisition. An acquisition means
the book is in hand — an open pre-order is an order record only; when the
arrival day is unknown the order date stands in for a book that was in print
when ordered, while a pre-ordered book stays undated (its order date predates
the book); never a release date (John, 2026-10-06/07). An order with
`contains` (omnibus) is one line — the volume — and its arrival takes the
omnibus path below instead of matching the volume's title. Orders without
`lines` keep the legacy text path.

`list: "bookboxes"` — Shereen's model: one row per book in a subscription-box
lifecycle, matching her Book Boxes sheet (`by` is `goblin`). `title` may be
empty — she pre-logs boxes before titles are announced. `want` is
Yes/Unsure/No; there is no paid field because subscriptions auto-charge
(`date` is the charge date):
```json
{"list": "bookboxes", "date": "2026-08-01", "vendor": "FairyLoot",
 "box": "Adult", "title": "Alchemised", "author": "SenLinYu",
 "want": "Unsure", "eta": "2026-09-01", "order": "3660411", "notes": ""}
```

### `order_update`
Update an existing order. Carries the same `list` discriminator. A
`bookmail` ref names the order by `id` (since 2026-12-02; the bundle strings
`date`/`order`/`books` ride along for an older inbox). A `bookboxes` ref is
the bundle strings `vendor`/`box`/`title`/`order`/`date` (charge date): the
box rows carry no id. Box `set` keys: `received` (date or "Yes"), `want`
(Yes/Unsure/No), `ordered` ("CANCELLED"), `tracking`, `eta`, `title`,
`author`, `vendor`, `box`, `order`, `notes`. Buying › Orders emits both.
An edit to a Book Boxes row makes it the app's row (`source = 'inbox'`). The
nightly sync of Shereen's sheet overwrites only the rows the sheet made, so the
edit stands even when her sheet still says otherwise. Before 2026-11-16 the
edit didn't do this, and a Received tapped in the app went back to blank
overnight.
```json
{"ref": {"date": "December 9, 2024", "order": "#TBBSUB247048", "books": "The Sun Eater 1-3",
         "series": "Sun Eater", "author": "Christopher Ruocchio"},
 "set": {"paid": "Paid", "delivered": "Fulfilled", "fulfil": "2026-07-26", "tracking": "1Z…"}}
```
Only keys present in `set` change. Values follow the sheet's vocabulary:
`paid` is `Paid`/`Unpaid`, `delivered` is `Fulfilled`/`Unfulfilled`, `fulfil`
is the arrival date. `delivered: "Fulfilled"` + a `fulfil` date is the UI's
"Arrived today" action. `ref.id` (the order's bundle `Id`, col 15 of Book
Mail Orders) is preferred when present; the strings remain as a fallback.
On an order with lines, `delivered: "Fulfilled"` settles every open line as
arrived on `fulfil` (the UI's "All arrived") and `"Cancelled"` cancels the
open lines; arrived lines stay arrived.

### `order_line_set` (migration 029)
One line of a Book Mail order changes state. `ref` names the order (`id`, or
the legacy `date`/`order`/`books`), `line` the line (`id` from the
`bookdb|Order Lines` tab, or `position`, or `title`+`series`+`seq`):
```json
{"ref": {"id": 184, "date": "2026-09-01", "order": "#TBBSUB826849", "books": "The Echoes Saga 4-6"},
 "line": {"id": 97},
 "set": {"status": "shipped", "tracking": "1Z…"}}
```
`set.status` is `ordered` | `shipped` | `arrived` | `cancelled`; `shipped_on`
and `arrived_on` default to today when the status changes without them.
Other keys: `tracking`, `eta`, `price`, `qty`, `title`, `author`, `series`,
`seq`, `notes`. `arrived` runs the same arrival as an order-level Fulfilled for that
one book (owned + dated acquisition, or an add proposal); on an omnibus order
the contained works are owned once the whole order is in. The order's
Delivered / Arrived / Tracking / Count follow its lines
(`refresh_order_status`). The dashboard emits one event per line — "All
shipped" with a tracking number is N events, one per open line.

**Editions (migration 035, 2026-11-04).** John: "how do I log that some of my
orders are deluxe versions of books I already own?" A line can be an EDITION
of a register book: `set` (and `order_new` lines) also take `book_id` (the
register book, validated), `edition` (e.g. "Deluxe Hardcover Edition") and
`edition_format` (a copies format, default Special Edition):
```json
{"ref": {"id": 536}, "line": {"id": 499},
 "set": {"book_id": 575, "edition": "Deluxe Hardcover Edition", "edition_format": "Special Edition"}}
```
Such a line arrives as its own `copies` row of that book (`record_edition`),
its acquisition carrying the format and the next PHYSICAL copy number when
the shelf already holds one (`copy_no`, migration 034) — the regular copy
stays. A book owned before the line arrives makes the edition copy #2 or
later, even with no acquisition on record, and keeps its first-acquired date
unless the edition is certainly earlier (2026-12-13). If the line arrived
plain before its edition was named, that arrival already marked the book
owned. In that case "owned before" means a first acquisition dated before
the arrival. Naming the edition on a line that has ALREADY arrived records the copy
then, and drops the add proposal that arrival parked for a "new" book. As a
safety net, a line whose title matches nothing but names an edition of one
register book — "The Shadow of What Was Lost (Deluxe Hardcover Edition)" —
arrives the same way (`split_edition`), never as an add proposal for a book
that exists. The dashboard's **Edition** button on each order line names the
book and edition; a Got it with an edition of a book already owned takes the
next copy number too.

**TBB through the Shop connector (migration 037, 2026-11-05;
jerry-bookdb/docs/TBB.md).** jerry's `tbb_shop_sync.py` writes Book Mail
orders from the Shop connector's order list. They are not inbox events, but
they go through the same `apply_order_new` / `apply_order_update`. Three
additions are visible here:
- `order_new` lines take `placeholder: true`. That is a line with no title,
  series or book (a subscription charged before its book is named), noted
  "book not announced yet". John's own month-ahead lines titled
  "Subscription credit" count the same. `order_line_set {title, author}`
  names it, and clears the note. An arrival of an unnamed placeholder is refused, whether
  through the line's `arrived` or the order's `delivered: "Fulfilled"`: it
  would own nothing. The dashboard's **Name the book** has Save and
  Save — arrived today.
- `set` (and `order_new` lines) take `isbn`: the edition's ISBN (digits/X,
  10 or 13, else dropped). An edition line carries it onto its copy at
  arrival, with the copy note "<store>: <the shop's name for the item>"
  (`orders.store_item`).
- A series is matched without its leading article ("The Sun Eater" = the
  register's "Sun Eater").

Bundle: Book Mail Orders gains `StoreItem` (col 16); Order Lines gains `ISBN`
(col 21).

## Consumer contract

1. List `inbox/*.json`, oldest first (filenames sort chronologically).
2. Validate the envelope; quarantine invalid files to `inbox/failed/` with a
   `.reason.txt` beside them — never delete silently.
3. Apply. Exact-match book/order refs; on no-match, convert to a proposal and
   still archive the event.
4. Move the file to `inbox/processed/YYYY-MM/` (same name).
5. If anything was applied, re-export the bundle and push to the dashboards
   repo as usual.

The live consumer implementing this contract runs on jerry inside the bookdb
codebase (the original `tools/apply_inbox.py` skeleton in this repo was
superseded by it and has been removed). This document is the contract of
record: dashboard-side event changes land here first.
