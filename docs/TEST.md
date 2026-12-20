# Test (the sandbox)

John, 2026-12-19, after looking at loreful.app: "let's try a test page just
to see what that could be rather than overwriting what we have now" and "a
new tab for just test where we can try it out". Test is a top-level section
beside the real ones. Nothing here replaces a tab yet. The ideas get tried
here first, and the ones he likes move into the real tabs.

What he took from the Loreful look:
- **Yes:** the series reading order, his own maps over time, clustering, the
  Hugo/Nebula wall, one search, and the right-hand panel and Map / Overview /
  List (both on a test page).
- **Hydrate:** "all of the metadata we can" (jerry `hydrate_meta.py`).
- **No:** "Pick for me" ("I have far too much to read"), "Something wrong?"
  ("it's just going to be me to you"), and copyable links.

## Explore

### One search, every kind

One box looks through:
- books in the register;
- series;
- universes;
- authors;
- Com's orders, by shop, order number or a book on a line;
- Shereen's ordered boxes;
- award entries not in the register;
- Plan themes and ideas;
- an ISBN.

The last hit is always "search outside". Each hit says what it is and what
tapping it opens: book page · series · reading order · universe ·
their series and books · order · its books · not in the register · Reading ›
Plan · Log › Books. This answers "identifying what could open, whether it's
the book detail, the collection detail, whether it's the order history". It
is meant to become the single search that replaces Home's, Register's and
Log's, once the shape is settled.

Book hits say "reading now" or "on Next up" when that's where the book is.
A work both readers have is one hit.

### The panel

A detail panel slides in at the right. On a phone it is a full sheet.
- **‹ ›** walks the list that opened it: the search hits, the map in its
  order, a cluster, the list's sort order, a trail, the awards wall. The
  arrow keys work too.
- **‹ Back** returns through what was drilled into from inside the panel
  (book → series → universe).
- **✕ or Esc** closes it.
- Leaving the Test section closes it.

What each page shows:
- **Book:** cover, series and number, authors, first publication, pages, the
  cluster. For each reader, where it stands, with the usual one-tap actions:
  ✓ Read, ▶ Reading, 📦 Got it, ＋ Next up, ✎. These are the same Log events
  as everywhere else. Also its copies and editions, its order lines, its Plan
  slots, its awards (the register's Hugos and Nebulas plus Wikidata's
  others), the About from the open sources, and its place in the series
  reading order.
- **Series:** the counts, a progress bar, and the **next step**. That is what
  is being read now and what comes after, or the next book to read or to
  get. Then the **reading order** (below), Plan themes naming the series, its
  awards, and the most-named genres, subjects, places and characters across
  its books. Two actions: 🔍 Look for missing volumes, and Open in Register.
- **Universe:** its series in reading order (`thUniverseOrder`), each folded
  open on its own reading order.
- **Author:** their series and standalones by first publication.
- **Order:** the lines with their state, each opening its book. "Open in
  Buying › Orders" goes to the real card. A **box** of Shereen's opens the
  same way.
- **Award entry** (not in the register): every Hugo and Nebula it has, and
  ＋ Track book (the Books form, prefilled) or 🔍 Track series.

### Reading order

- The numbered books come in order.
- A half number (1.5), or a Short Stories volume, sits among them with a dot
  instead of a number.
- A volume with no number comes after, under "Unnumbered".
- An omnibus on the copies layer says so. When every book in it is already
  in the register it says "omnibus of N · nothing new to read".
- Marks: read (filled) · owned (gold) · needed (coral ring) · not out yet
  (dashed).

### Explore, four ways

John, of the first Map (2026-12-19): "just a long list of books/series for
explore is just a wall of text that doesn't help - how did loreful do it?
give me several options for explore to see how we can rethink the UI."

**How Loreful does it:** it never prints a catalogue.
- A genre map holds 40–140 series. Time runs down the page in named eras,
  and each series is a small star with a short label and three "first
  books" ticks.
- Its Overview is bare dots.
- Its Atlas (490 worlds) names only its 60 constellations and a few
  landmarks.
- Everything else is a tap into the side panel.

The first Map here put every series and standalone (1,126 for Com) on one
page as text, decade by decade.

Four options now sit over the same **stars**. A star is a series or a
standalone book; under Both, a work both readers have is one star.
- Each option opens the same panel, and ‹ › walks the stars in the order
  shown.
- The device remembers the option last picked.
- `#explore/sky`, `#explore/shelves`, `#explore/mosaic`, `#explore/eras`
  and `#explore/list` open one directly.
- The scope chips narrow every option to a family.

#### Sky

The whole shelf as a night sky, one constellation per cluster.
- **Layout:** a constellation's stars sit on a golden-angle spiral, biggest
  at the heart. The constellations gather with their family: fantasy on
  one side, science fiction on the other, with comics, tabletop, horror,
  fiction and nonfiction around them. On a phone the sky turns portrait.
- **States:**
  - Read-through stars glow, and are joined to each other by their
    shortest links, so a constellation grows as the reading does.
  - A star under way carries a progress ring.
  - On the shelf is dim, needed is red, and not out yet is dashed.
- **Names** come in where they fit: constellation names first, then a
  trail's stars, then the read and the biggest. More appear on zooming in.
- **Moving around:**
  - Drag to move; pinch, scroll or + − to zoom; ⤢ shows the whole sky.
  - A constellation's name flies there; a star opens its page.
  - A **trail** (Next up, a Plan theme, a universe in reading order) draws
    its path, numbers its stars, and lists its steps below.

#### Shelves

A row of covers per cluster, grouped by family.
- Each series shows its **next book**, or its last when read through.
- A **badge** says 3/7 (under way), ✓, need or soon.
- A **bead per book**, in reading order: read · reading now · on the shelf ·
  needed · not out yet. Past ten books the beads become a bar.
- Series under way come first and read-through ones last. See all wraps a
  row.

#### Mosaic

The library as tiles sized by books, grouped by family. Each cluster fills
from the bottom as it's read.
- **Tapping a cluster** opens its series as tiles:
  - read through is solid;
  - under way is part-filled;
  - on the shelf is pale;
  - needed is striped;
  - not out yet is outlined.
- **Its standalones** share one tile, which opens into a mosaic of its own.
- A family's header opens that family, and the breadcrumb goes back.

#### Eras

Loreful's genre map on the register, one cluster at a time.
- **Picking a cluster:** a ‹ picker › grouped by family. Until one is
  picked it opens on the cluster most read through, leaving aside the
  "other"s, tabletop and comics.
- **The map:** first publication by decade down the page. Each star shows
  its author, year and beads, as Names or as bare Dots.
- **Threads:** pointing at a star traces its universe's series (else its
  author's) through the eras and fades the rest. Lines drawn all the time
  through a wrapping grid read as noise, so they come on demand.

#### List

The sortable table: name, author, first year, cluster, books, read, owned
and state. The first 400 rows show, with more on request.

### Years

A star's year is its earliest book's first publication: Wikidata's year when
Wikidata has one, else the register's FirstPub, else Open Library's.

The register's FirstPub is the earliest year *any* source ever gave, and it
had picked up strays: Virtual Light as 1743, The Talisman as 1925, Dark Age
as 2015. Wikidata's curated year keeps those off the wrong decade here.

On 2026-12-19 John had the register fixed (jerry
`jobs/fix_1219_firstpub_genres.py`). The 42 years Wikidata contradicted
now match it. Crucible (1998) was the register being right. Books Wikidata
hasn't placed can still carry a stray: The Final Empire and The Alloy of
Law say 2001.

### Clusters

John: "I don't necessarily know we need similar by rather than just the
genre or subgenre, but let's at least get that clustering."

A book's **family** comes from the register:
- **Tabletop RPG:** sub-genre TTRPG.
- **Comics & manga:** media Manga, Comics or Graphic Novel, or genre
  Superhero.
- **Horror**, **Science fiction** (Scifi or Science Fantasy), **Fantasy**
  (any fantasy genre) and **Nonfiction** (Nonfiction, History or Philosophy)
  by genre.
- **Other fiction:** everything else.

Some books belong to a cluster outright:
- TTRPG;
- manga, superhero comics, or other comics;
- a game-world universe (Forgotten Realms, Dragonlance, Shadowrun… → Shared
  worlds & tie-ins; Star Wars, Star Trek, Warhammer 40k… → Star Wars &
  shared universes);
- Discworld and its sub-series → Comic & cozy fantasy.

Every other book is **scored** against its family's clusters, by the words
its facets carry:
- a Wikidata or Open Library genre or form counts 3;
- the register's own genre and sub-genre count 4;
- an Open Library subject heading or franchise counts 1;
- a generic word counts half. These are marked `~` in `LAB_CL`: "High
  fantasy", "Fantasy, epic", wizards, dragons, "Interplanetary voyages",
  "Life on other planets". They sit on nearly every secondary world or
  spaceship, so a specific word beside them decides.

Words ending in `*` are stems ("dystopi*").

A **series' books vote**: each votes for its best cluster on any signal at
all. Only clusters that reach 2 summed over the whole series can win, and a
tie goes to the higher sum. One odd book can't swing a series: The Hobbit
(juvenile fantasy) sits in Lord of the Rings, whose other three books say
high fantasy. Weak but steady evidence still counts: Red Rising carries
"Dystopia" once per book. The broad clusters (Epic & high, Space opera) sit
last in their family, so they lose ties.

When the register's genre is Fantasy and **every** genre the sources give
says science fiction, or the other way round, the sources decide the family.
The page then says "register says Scifi · sources say Fantasy", so the
register can be fixed if they're right. "Science fantasy" counts for both
sides. On 2026-12-19 that flagged The Poppy War, Empire of the Vampire,
Dandelion Dynasty, Dead Djinn, Ile-Rien, Tyrant Philosophers, Between Earth
and Sky, After the War, The Martian Chronicles and Discworld (filed as
Scifi), and the Locked Tomb (filed as Fantasy). John had all eleven refiled
the same day, Shereen's copy of The Poppy War with them, so the chip no
longer shows for them. This is how Red Rising lands in Dystopia & post-apocalypse
rather than grimdark: John doesn't count it as grimdark, and Loreful itself
calls it "usually sold as dystopian adventure".

The clusters (`LAB_CL` in index.html):

| Family | Clusters |
| --- | --- |
| Fantasy | Epic & high · Grimdark & dark · Rogues, thieves & heists · Sword & sorcery · Urban & paranormal · Comic & cozy · Myth, fairy tale & retelling · Historical & gaslamp · Romantasy · LitRPG & progression · YA & coming of age · Shared worlds & tie-ins |
| Science fiction | Space opera · Military SF · Dystopia & post-apocalypse · Cyberpunk & near future · Hard SF & first contact · Time travel & other worlds · Comic SF · Star Wars & shared universes |
| Horror | Cosmic · Supernatural |
| Other fiction | Mystery & thriller · Historical fiction · Romance · Classics · Literary & general |
| Nonfiction | History · Science & nature · Mind, philosophy & belief · Lives, memoir & travel · Society & ideas · Craft, games & art |

Every family also has an "other". The clusters are suggestions only: the
register's genre and sub-genre stay John's.

## Awards wall

Hugo and Nebula side by side, Best Novel or Best Novella, years down:
- The **winner is a tile** lit for the header's reader: read · on the shelf ·
  tracked · not in the register.
- The **finalists are dots** under it.
- **♛ marks a double crown:** the same work won both.
- Chips: **Double crowns only**, and **Fade what's read**.
- Tiles and dots open the panel: the book's page when it's in the register,
  else the award entry with ＋ Track book.
- The metrics count winners read per award, the double crowns (and how many
  are read), and the winners not tracked.

The Nebula rows come from jerry's `fetch_awards.py`. Collecting › Awards has
Hugo / Nebula chips of its own (docs/AWARDS.md).

## Data

- **The bundle:** as every tab reads it.
- **`data/facets.json`:** loaded only when Explore opens, so the everyday page
  never carries it. jerry's `publish_facets.py` writes it beside the bundle
  from `book_facets` and `book_links` (migration 042), which
  `hydrate_meta.py` fills from Open Library and Wikidata (jerry
  docs/HYDRATE.md).
  - Per book id: genres, subjects, places, times, characters, forms, series,
    franchises, awards, Wikidata's and Open Library's first years, pages, and
    the two ids.
  - When the file isn't there, clusters lean on the register alone and the
    panel's About says so.

## For discussion: one search in place of three

John: "We can discuss how home, register, and log … can use the same search,
but identifying what could open … I think that needs work." This is a
proposal, not built:

- **Where it lives:** one 🔍 in the header on every page. On a phone it opens
  a full-screen search sheet, with 📷 Scan inside it. Home's box becomes this
  search.
- **What it finds,** grouped as on Test, each hit labelled with what it
  opens:
  - books;
  - series;
  - universes;
  - authors;
  - orders and boxes;
  - the Plan;
  - award entries not tracked;
  - then **not in the register:** the Book Club list and Open Library /
    Google Books / Apple Books, with ＋ Track and ＋ Track + Next up as on Home
    today;
  - an ISBN: the exact edition on file, else the outside lookup.
- **What it opens:** a book or series page. That page carries every action
  Home's rows carry now: ＋ Next up, ▶ Reading, ✓ Read, 📦 Got it, ✎.
- **What goes:**
  - Home's own box (it is this one).
  - Register's box: Register stays the browse-every-series tiles.
  - Log › Books' box: Log keeps the add form, ISBN and scan, and Track a whole
    series.
- **Open questions:**
  - Should the outside sources be asked automatically as he types (Home
    today), or only on "search outside" (Test today)?
  - Should a hit open the panel, or jump to the tab where the thing lives?
  - Header icon everywhere, or the box on Home only?

## Harness

- "Test: one search names what each hit is and what it opens"
- "Test: a hit opens the panel and ‹ › walks the hits"
- "Test: sky, shelves, mosaic, eras and list each draw the stars"
- "Test: the mosaic tiles its whole area, in proportion, without overlaps"
- "Test: clusters — family by register, a series sums its books"
- "Awards: Hugo and Nebula stay apart, and the wall shows both"
