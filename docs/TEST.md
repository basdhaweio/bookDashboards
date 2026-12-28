# Explore and the Awards wall (tried first on Test)

John, 2026-12-19, after looking at loreful.app: "let's try a test page just
to see what that could be rather than overwriting what we have now" and "a
new tab for just test where we can try it out". Test was a top-level section
beside the real ones. The ideas got tried there first, and the ones he liked
were to move into the real tabs.

## Moved into Tracking (2026-12-28)

John: "I like the Test categories (both Explore and Awards Wall) can they
both be moved into Tracking? we'll tweak from there".
- They are **Tracking › Explore** and **Tracking › Awards wall**, after
  Rooms. Test has left the bar.
- Old links land on them: `#test/labexplore`, `#test/labawards`, or a last
  visit to Test. `#explore/<option>` opens Tracking › Explore.
- On a phone, Tracking's tab bar scrolls sideways; the open tab is kept in
  sight.
- Shereen's version has them too, on her books. Test was hidden from her bar
  as John's sandbox, but these are Tracking tabs now.
- The code keeps its `lab*` names (`LAB`, `renderLabExplore`,
  `tab-labexplore`, `tab-labawards`).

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
- Any other tab closes it.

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

### Explore: Sky, Shelves, Flow, Eras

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

The options sit over the same **stars**. A star is a series or a standalone
book; under Both, a work both readers have is one star. Round 2 (2026-12-19)
offered Sky, Shelves, Mosaic and Eras. John, 2026-12-20: "I like sky but the
names of every series muddies it", Shelves "looks ok, except the sequencing
and categorization", "drop mosaic but I like eras", and from the Mosaic, the
"where did my money go" chart: the Flow below took its place.
- Each option opens the same panel, and ‹ › walks the stars in the order
  shown.
- The device remembers the option last picked.
- `#explore/sky`, `#explore/shelves`, `#explore/flow`, `#explore/eras` and
  `#explore/list` open one directly.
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
- **Names:** only the constellations' (where they fit). A series' own name
  shows when you point at its star, which gets a gold ring; a trail's stars
  carry their step number. On a phone, a tap opens the star's page.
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
- **Order:** a universe's series sit together under its name, in order of
  first publication (Farseer, Liveship, Tawny Man, Rain Wild, Fitz and the
  Fool). The groups and the lone series go under way first, read through
  last. See all wraps a row.

#### Flow

John: "those graphs where on the left is a full bar of all of a count and it
gets split into branches off to the right as further refinement gets put
into place … a common financial graph of 'where did my money go'". That is a
**Sankey diagram**.
- **The bar:** the library, or the family the scope chip picks, is one bar on
  the left. It splits into families, then clusters, and ends in what each
  book is: read · reading now · on the shelf · needed · not out yet.
- **Width** is books. The Series toggle counts series and standalones
  instead, each by its state (read through, under way…).
- **Opening a cluster** splits it into its biggest universes and series. A
  universe's series travel together (Shannara, the Cosmere, Realm of the
  Elderlings), so twenty bands (twelve on a phone) cover most of a cluster.
  The rest are "N more series" (a tap adds 20) and the standalones. A
  universe or a series opens its page.
- **Pointing** at a node or a band lights its flow and gives its numbers,
  with a bar of read / reading / shelf / needed. A family or a cluster opens
  on a tap, a series opens its page, the root goes back up, and so does the
  breadcrumb.
- **On a phone** it keeps one step between the bar and the end: families,
  then a family's clusters, then a cluster's series. Each number sits under
  its name.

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
now match it. Crucible (1998) was the register being right. Four more
turned up in Eras that night and were fixed too
(`fix_1219_firstpub_more.py`): The Final Empire 2006, The Alloy of Law 2011,
The Fall of Gondolin 2018, Shereen's The Blood of Olympus 2014. Books
Wikidata hasn't placed can still carry a stray.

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
- the register's own genre and sub-genre count 4. The sub-genre is the
  book's and its **series'**: the register keeps it on the series (the
  'Butthead Series' sheet). Until 2026-12-20 only the book's was read, and
  that is blank almost everywhere. So Farseer sat in Grimdark on Open
  Library's "Assassins" although the register says Epic Fantasy (John:
  "realm of the elderlings is high fantasy not grimdark"). Reading it moved
  49 series, every one to where the register already had it: First Law,
  Malazan and A Song of Ice and Fire to Grimdark, Powder Mage to Historical
  & gaslamp, Kushiel to Romantasy, Skyward to Space opera. Shereen's series
  without a sub-genre borrow John's same-named series by the same author
  (her Mistborn), never a namesake (her Villains is Schwab's, his the D&D
  novels);
- an Open Library subject heading or franchise counts 1;
- a generic word counts half. These are marked `~` in `LAB_CL`: "High
  fantasy", "Fantasy, epic", wizards, dragons, "Interplanetary voyages",
  "Life on other planets". They sit on nearly every secondary world or
  spaceship, so a specific word beside them decides. Plot words count half
  too: "Assassins", "Mercenary troops", "Magicians" sit on Farseer, Riyria
  and Riftwar as much as on grimdark or urban fantasy.

Words ending in `*` are stems ("dystopi*").

A **series' books vote**: each votes for its best cluster on any signal at
all. Only clusters that reach 2 summed over the whole series can win, and a
tie goes to the higher sum. One odd book can't swing a series: The Hobbit
(juvenile fantasy) sits in Lord of the Rings, whose other three books say
high fantasy. Weak but steady evidence still counts: Red Rising carries
"Dystopia" once per book. The broad clusters (Epic & high, Space opera) sit
last in their family, so they lose ties.

Two fallbacks keep the "other"s small:
- **Leaning broad:** when no cluster reaches 2 but what there is leans to
  the broad cluster ("High fantasy" on one book of Licanius, "Fantasy, epic"
  on The Faithful and the Fallen), the series goes there, not to "other".
- **Its universe:** a series still in "other" takes the cluster most of its
  universe's books (in its family) have. Riyria Revelations, Riyria
  Chronicles and The Rise and Fall join Legends of the First Empire in Epic,
  Dune 7 and the Caladan Trilogy join Dune, Arcanum Unbounded the Cosmere.

A game world is matched by the start of its universe's name, so "Star Wars
Legends" and "Star Wars Canon" reach Star Wars & shared universes.

Under Both, the two fallbacks took Fantasy — other from 125 stars to 92.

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

## Register fixes found here

- **2026-12-19** (jerry `jobs/fix_1219_firstpub_genres.py`,
  `fix_1219_firstpub_more.py`): the years and the eleven genres above.
- **2026-12-20** (jerry `jobs/fix_1220_sequence_genres.py`), from John's
  "Paolini's Inheritance has Murtagh and Eragon both as 1":
  - **Numbers:**
    - Murtagh is Inheritance 5.
    - Old Man's War takes Goodreads' numbers: the novels 1–7, Questions for
      a Soldier 1.5, The Sagan Diary 2.5, After the Coup 4.5. It had The Last
      Colony 3 before The Ghost Brigades 5.
    - Sandworms of Dune moves from Dune (as 2) to Dune 7 (2).
    - The Return of the Dwarves Part 2 is 7, and Part 1 loses "Retrun".
    - S.A.C Vol 6 is 6, Fantastic Voyage II 2, Doomsday Clock 2, Bastard's
      Honor (Daindreth) 6, The Umbrella Academy: Plan B 5.
    - Shereen's duplicate Lore Olympus Vol 11 (from a Book Notification
      digest) is retired into her own row.
    - Series of loose books all numbered 1 (the Firefly novels, Grand Tour,
      Zelda) stay as they are.
  - **Universe:** NK Jemisin's Inheritance trilogy no longer shares
    Paolini's "Inheritance" universe.
  - **Shereen's genres**, by the 2026-12-19 rule:
    - Fantasy: Mistborn, Shades of Magic, The Bone Season, The Chosen and
      the Beautiful, Threads of Power, Celestial Kingdom Short Stories.
    - Scifi: Arc of a Scythe and The Lunar Chronicles, with their short
      stories.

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
- **What it finds,** grouped as on Explore, each hit labelled with what it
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
    today), or only on "search outside" (Explore today)?
  - Should a hit open the panel, or jump to the tab where the thing lives?
  - Header icon everywhere, or the box on Home only?

## Harness

- "Explore: one search names what each hit is and what it opens"
- "Explore: a hit opens the panel and ‹ › walks the hits"
- "Explore: sky, shelves, flow, eras and list each draw the stars"
- "Explore: the flow keeps every book — each column sums to the whole, a node
  passes on what it takes in"
- "Explore: clusters — family by register, a series sums its books"
- "Explore: clusters — the register's series sub-genre decides, plot tags count
  half, a universe fills in"
- "Awards: Hugo and Nebula stay apart, and the wall shows both"
- "Tracking carries Explore and the Awards wall: no Test in the bar, old
  links land there, another tab closes the panel"
