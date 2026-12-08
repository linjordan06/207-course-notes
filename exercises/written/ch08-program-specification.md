# Chapter 8 exercises: Program Specification

Answers to [§8.5 Exercises](../../08-program-specification.md#85-exercises).

## Question 1: Noun–verb analysis and a UML class diagram

> *A **library** lets **members** borrow **items**. Each item has a **title** and a
> unique **catalogue number**. **Books** can be borrowed for **three weeks**; **DVDs**
> can be borrowed for **one week**. Some items are **reference-only** and cannot be
> borrowed at all. Members log in with a **member number** and can place a
> **hold** on an item that is currently on **loan**. **Librarians** can add new
> items to the **catalogue** and can waive a member's **late fee**.*

### 1. Nouns and candidate classes

| Noun | Decision | Why |
| --- | --- | --- |
| item | **class** `Item` (abstract) | What the library lends and catalogues. Every real item is a book, a DVD or a reference-only item. |
| book, DVD | **classes** `Book`, `DVD` | Kinds of item the specification names. They differ only in loan period (see part 3). |
| reference-only (item) | **class** `ReferenceItem` | A kind of item that supports fewer operations than the others. |
| member | **class** `Member` | Borrows, places holds, owes late fees. |
| librarian | **class** `Librarian` | Adds items and waives fees, which members can't do. |
| hold | **class** `Hold` | It has to be remembered after it's placed, and it records who placed it and when. |
| loan | **class** `Loan` | "On loan" is state with its own data: who has the item and when it's due back. Late fees need the due date. |
| catalogue | **class** `Catalogue` | The collection items are added to and looked up in. It enforces that catalogue numbers are unique. |
| library | **class** `Library` | Holds the catalogue and the members, so it can find a member at log-in. (It could also be rejected as "the system itself". It's kept because log-in needs an owner.) |
| title, catalogue number | rejected: attributes | `String` fields of `Item`. |
| member number | rejected: attribute | A `String` field of `Member`, used to log in. |
| three weeks, one week | rejected: attribute values | The value of a loan-period field (21 and 7 days). |
| late fee | rejected: attribute | An amount (`double`) a member owes. |

### 2. Verb phrases and responsibilities

| Verb phrase | Responsibility | Class |
| --- | --- | --- |
| members borrow items | `Member.borrow(item, today)`. It asks the item to `lendTo(member, today)`, which creates the `Loan` with its due date. | `Member`, `BorrowableItem` |
| can be borrowed for three weeks / one week | `getLoanPeriodDays()` | `BorrowableItem` (value set by `Book`/`DVD`) |
| cannot be borrowed at all | *no* borrow method: reference items aren't `BorrowableItem`s | `ReferenceItem` |
| log in with a member number | `logIn(memberNumber)`, which finds the member | `Library` |
| place a hold on an item | `Member.placeHold(item, today)`, which asks the item to `addHold` | `Member`, `BorrowableItem` |
| (an item that is) currently on loan | `isOnLoan()` | `BorrowableItem` |
| add new items to the catalogue | `Librarian.addItem(item)`, which delegates to `Catalogue.addItem` | `Librarian`, `Catalogue` |
| (each item has a) unique catalogue number | reject a duplicate number in `addItem` | `Catalogue` |
| waive a member's late fee | `Librarian.waiveLateFee(member)`, which calls `Member.clearLateFee()` | `Librarian`, `Member` |

Implied, not stated as verbs: returning an item (`returnItem`) and charging a late
fee when the return is overdue (`Loan.isOverdue`, `Member.chargeLateFee`). Without
them, "late fee" and "currently on loan" would have nothing to change them.

### 3. Inheritance and interfaces

- **Borrowable vs. reference-only.** `borrow` and `placeHold` don't belong on
  `Item`. If they did, `ReferenceItem` would have to inherit them and throw or do
  nothing, which breaks Liskov substitution. So borrowing is its own branch:
  `Item <|-- BorrowableItem` and `Item <|-- ReferenceItem`.
  I used an **abstract class** rather than a `Borrowable` interface for two reasons.
  Borrowing comes with **state** (the loan period, the current loan and the hold
  queue), and an interface can't hold state, so `Book` and `DVD` would each have
  to repeat it. And every borrowable thing in the specification is an `Item`, so
  there is no second hierarchy for the capability to cut across. If something
  that isn't an `Item` became borrowable later (a study room, a laptop), I would
  extract a `Borrowable` interface then.
- **Book vs. DVD: subclass or field?** They differ only in the loan period, so
  that is a **field** (`loanPeriodDays`) in `BorrowableItem`, passed up through
  the constructor (21 or 7). It isn't an overridden method, so no behaviour varies
  by subclass. `Book` and `DVD` stay as classes only because the specification
  names them, and they are the natural place for data that will differ later
  (an author, a running time). If that never happens, they could collapse into
  `BorrowableItem` with a `Format` enum.
- **Member and Librarian.** The specification gives them nothing in common. Only
  members are said to log in, and only with a member number. Librarians aren't
  said to borrow, owe fees or log in. A common `User` supertype would be guessed
  generality with nothing in it, so I left it out and would ask the client:
  *do librarians log in? Can a librarian also borrow?* If librarians do log in,
  extract an abstract `User` holding the login id. If a librarian can also
  borrow, give the `Librarian` a `Member` account (composition) rather than
  `Librarian extends Member`. Otherwise every librarian would inherit holds and
  late fees even if they never borrow.

### 4. The UML class diagram

The diagram is in
[plantuml/exercises/library-uml-starter.puml](../../plantuml/exercises/library-uml-starter.puml).
In summary:

```
Item (abstract)
├── BorrowableItem (abstract)   loanPeriodDays, currentLoan → Loan, holds → * Hold
│   ├── Book                     LOAN_PERIOD_DAYS = 21
│   └── DVD                      LOAN_PERIOD_DAYS = 7
└── ReferenceItem

Library  → 1 Catalogue, → * Member         Loan → 1 Member (borrower)
Catalogue → * ReferenceItem, → * BorrowableItem   Hold → 1 Member
Librarian → 1 Catalogue
```

`Catalogue` keeps reference items and borrowable items in separate maps. So
`findBorrowable(catalogueNumber)` can return a `BorrowableItem`, or `null` for a
reference-only item, with no cast or `instanceof`, and `findItem` still finds
either kind.
