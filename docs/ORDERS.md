# Orders (one view, one vocabulary)

John, 2026-12-02: "I want to unify the tracking, updating, and location" of
orders. Home, Buying › Book Orders and Log › Orders each had their own look,
words and buttons. Now:

- **Buying › Orders** is the one place orders are seen and updated. Log ›
  Orders is gone; `#order`, `#order/<id>` and an old `#log/logorders` link
  land here.
- **Home › Arriving** is a small window onto the same orders: the same rows
  and the same buttons, for **this week or this month** (a switch, kept per
  device in `localStorage` `library-home-arrive`).
- **The TBR, Coming Up, the flyer and Home's New to get** ask one question,
  `ordOpenFor(book, owner)`, and show one badge, `ordChip`. Tapping the badge
  opens that order.

## Two ledgers

| | Com | Shereen |
|---|---|---|
| table | `orders` + `order_lines` (Book Mail) | `book_boxes` (her sheet's Book Boxes tab) |
| unit | an order with a line per book; each book ships and arrives on its own | one row per book |
| key in the view | `m<order id>`, a line `l<line id>` | `b<index in G.boxes>` |
| update ref | `{id}` (+ the bundle strings) | the bundle strings incl. charge date |

The header's reader decides whose orders show: Com, Shereen, or both (tinted
teal / purple under Both).

## Words and colours (`ORD_STATE`)

| state | badge | meaning |
|---|---|---|
| Ordered | gold | on order, not shipped |
| Shipped | teal | status shipped, or a ship date or tracking number on it |
| Late | coral | not shipped and its date (the release, for a pre-order) has passed |
| Arrived | green | in hand |
| Cancelled | gray | |
| Not ordered yet | gray | one of Shereen's pencilled-in boxes |

**unpaid** is a separate small flag. **pending** means only "waiting for
jerry to sync". Fulfilled / Unfulfilled are stored values and never shown.

An order's badge comes from its books: Late if any is late, else Shipped if
any shipped, else Ordered; Arrived when all are in. An order is **open** while
a book is still to come or it is unpaid (`ordMailOpen`).

## The view

1. **Tiles**: open orders (unpaid), books on the way (shipped), arriving this
   week, late, arrived this year, top shop this year, days to arrive. Days to
   arrive is the median, over the last year, from the order date (or the
   release, when that came later) to the arrival. Arrivals dated the day of the
   order are left out: they are shop pickups, or arrivals logged with the
   order's date.
2. **＋ New order**: Com's order form (shop chips, a line per book, "Series
   4-6" becomes three lines) or, under Both or Shereen, her box form. The
   flyer's "Log as orders" sends the same event with the same defaults (Paid,
   the release as the line's due date).
3. **Open orders**: one card each. Late first, then shipped, then by the
   soonest date, then undated. Orders logged here that jerry hasn't applied
   yet sit on top as "pending · new". Tap a card for its books and actions:
   - per book: **Arrived** (a date, today by default, so it can be back-dated),
     **Shipped** (optional tracking), **Name it** (a TBB month whose book isn't
     announced yet), **Edition**, **✎** (due date, price, copies, tracking),
     **✕** (cancel the book, with a confirm);
   - per order: Mark paid, All arrived, All shipped, Edit details, Cancel
     order.
4. **History**: every order, newest first, filtered by year and shop. A row
   opens the same card under itself. An open order's row jumps to its card.

## Home › Arriving

`LOG.homeArriving(days)` lists books shipped, late, or due within 7 or 30 days,
plus one just marked arrived and still pending. The rows and buttons are the
Orders view's own (`ordRowHTML`, compact: Arrived / Name it, Shipped). The
footer gives the next date after the window and how many have no date yet.
The "N books late" chip counts books.

## Code

Top level, shared: `ORD_STATE`, `ordBadge`, `ordIso` / `ordDate` (order dates
come as ISO or "May 9, 2025"), `ordLineState`, `ordMailState`,
`ordMailOpen`, `ordBoxState`, `ordKey`, `ordOpenFor` (with `ordIndex`, built
once per data load), `ordChip`.

Inside `LOG`: `renderOrders`, `ordEntries`, `cardHTML` / `bodyHTML` /
`ordRowHTML`, `ordSlot` (the small forms), the actions (`doLineSet`,
`doOrderUpdate`, `doBoxUpdate`, `saveOrderEdit`, `saveBoxEdit`, …),
`homeArriving`, the new-order forms, and `linesWithPending` (the pending
overlay: `order_line_set` events still in the inbox).
