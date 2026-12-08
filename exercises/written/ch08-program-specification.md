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

## Question 2: Scenario walk-through

> *A member places a hold on an item that is currently on loan.*

**Inputs:** Alice (member `M1`) has *Clean Architecture* (a `Book`, catalogue
number `B-1`) on loan. Bob (member `M2`) is logged in and asks for a hold on
`B-1`.

**Pass 1.** The first draft came from Question 1's noun–verb analysis. It had
`Catalogue.findItem` only, did not model loans, and stored holds nowhere.

1. Bob asks for a hold on `B-1`. `Member` (Bob) is responsible, but needs the
   item object. He asks `Catalogue.findItem("B-1")`, which returns an `Item`.
2. **Gap:** `Item` has no hold operation, and it must not have one, because
   reference-only items can't be held. **Fix:** `Catalogue` keeps borrowable and
   reference items in separate maps and gains
   `findBorrowable(catalogueNumber) : BorrowableItem`, which returns `null` for a
   reference-only item. Start again.

**Pass 2.**

1. `Catalogue.findBorrowable("B-1")` returns the `Book`.
2. `bob.placeHold(book, today)` asks the book to `addHold(bob, today)`.
3. **Gap:** the specification only allows holds on items that are on loan, and
   nothing knows whether `B-1` is. **Fix:** add a `Loan` (borrower and due
   date), a `currentLoan` field and `isOnLoan()` on `BorrowableItem`.
   `lendTo` sets the field and `returnItem` clears it. Start again.

**Pass 3.**

1. and 2. As before.
3. `book.isOnLoan()` returns `true`, because `currentLoan` is Alice's loan.
4. The book creates a `Hold` for Bob.
5. **Gap:** nothing remembers the hold. The candidates were Bob (a list of his
   holds), Alice's `Loan`, and the item itself. The hold is needed again when the
   book comes back, to find who is next in line. At that moment the item is
   the object that exists and is easy to find. The `Loan` ends at the return,
   and searching every `Member`'s holds for `B-1` would be awkward. **Fix:**
   `BorrowableItem` keeps `holds : List<Hold>` in the order they were placed.
   `Hold` records `member`, to know who is next, and `placedOn`. Start again.

**Pass 4.**

1. `Catalogue.findBorrowable("B-1")` returns the book. (`Catalogue`)
2. `bob.placeHold(book, today)` calls `book.addHold(bob, today)`. (`Member` →
   `BorrowableItem`)
3. `book.isOnLoan()` returns `true`. (`BorrowableItem`, using its `Loan`)
4. The book checks that Bob isn't the current borrower
   (`currentLoan.getBorrower()`) and isn't already in the queue
   (`Hold.getMember()` for each hold). (`BorrowableItem`, `Loan`, `Hold`)
5. The book creates `Hold(bob, today)`, adds it to the end of `holds`, and
   returns it. (`BorrowableItem` → `Hold`)
6. `placeHold` returns the `Hold`, so the system can confirm the hold to Bob,
   along with his place in the queue. (`Member`)

Pass 4 needed no changes, so the design has **stabilized**. The diagram from
Question 1 is this final version. The failure paths are covered by the same
classes:

- A reference-only item: `findBorrowable` returns `null`, so there is nothing to
  hold.
- An item that isn't on loan: `addHold` refuses, because the member can simply
  borrow it.
- Alice holding her own book, or Bob holding twice: step 4 refuses.

Holds pay off at the return. `returnItem` clears the loan, and `lendTo` only
lets the first member in `holds` borrow the item next.

### Who should know whether an item is currently on loan?

1. **The item (`BorrowableItem`, through `currentLoan`). This is my choice.**
   - *Makes easy:* the object you already have answers directly. `addHold` can
     enforce "only while on loan" by itself, with no collaborators. Loan state
     sits next to the hold queue it decides about.
   - *Makes awkward:* loan state is spread across every item in the catalogue.
     Answering "which loans are overdue?" or "what does Alice have out?" means
     scanning all items. If `Member` also kept a list of its loans, the two
     would have to be kept in sync.
2. **A central loan register** (in `Library`, or a `LoanRegister` class mapping
   catalogue number to `Loan`).
   - *Makes easy:* one place answers every loan question, including reports
     across items and members. Items become simple data that never change.
   - *Makes awkward:* every "is this on loan?" check has to go through the
     register, so it must be passed to anything that asks. The item can no
     longer enforce its own hold rule. The register tends to collect more and
     more responsibilities and grow into a god class.
3. **The member** (each `Member`'s list of loans). I rejected this: "is `B-1` on
   loan?" would mean searching every member.

Every question this specification asks is about **one item** ("can I hold
this?"), so the item should know. If the library later wants reports such as
overdue lists, a register can be added as an index that `lendTo` and
`returnItem` keep up to date.

## Question 3: From a user story to a use case

> **User story:** As a student, I want to reserve an available study room for a
> particular time so that my group has a place to meet.

**Use Case: Reserve a Study Room**

**Primary actor:** Student

**Preconditions:**

* The student is signed in.
* The student has selected a room, a date and a time.

**Trigger:** The student asks to reserve the selected room for the selected date
and time.

**Success outcome:** A reservation of that room, at that date and time, is
recorded for the student. No one else can reserve the room for an overlapping
time. The student sees a confirmation showing the room, date and time.

**Main success scenario:**

1. The student asks to reserve the selected room for the selected date and time.
2. The system checks that the room has no reservation overlapping that time.
3. The system records the reservation for the student.
4. The system shows the student a confirmation with the room, date and time.

**Extensions:**

* **2a.** The room has become unavailable for that time since the student
  selected it, for example because someone else reserved it first.
  1. The system tells the student that the room is no longer available at that
     time, and invites them to choose another time or room.
  2. No reservation is recorded and the system's state does not change. The use
     case ends.
* **3a.** The system cannot record the reservation, for example because the
  booking service is unreachable.
  1. The system tells the student that the room was **not** reserved and that
     they may try again.
  2. No reservation is recorded, so the room stays available to everyone. The
     use case ends.

### Reviewing the draft

* **One user goal?** Yes: reserving one room for one time. Searching for rooms,
  and cancelling or changing a booking, are separate use cases.
* **Preconditions are facts, not hidden steps?** Yes. "Is signed in" and "has
  selected a room, date and time" describe the state at the start. Signing in
  and choosing a room happen before this use case begins.
* **Each step is an actor action or an observable system responsibility?** Yes.
  Step 1 is the student's action, and steps 2–4 are things the system does or
  shows.
* **Failure paths kept apart from the success path?** Yes. Both live under
  Extensions, each tied to the step where it can happen (2a, 3a).
* **Is the success outcome testable?** Yes. After a success, the reservation
  exists, a second reservation for an overlapping time is refused, and the
  confirmation shows the room, date and time.
* **No premature commitment to UI widgets, classes, methods or databases?** Yes.
  It says "asks to reserve" rather than "clicks the Book button". It says
  "records the reservation" rather than naming a table or a DAO.

**Scope check.** "Manage all of my room bookings" is an epic: it holds several
goals (reserve, view, change, cancel), each its own use case. "Build the
room-booking form" is a task: it names a piece of UI, not a user or a benefit.
"Reserve an available study room for a particular time" sits between them. It
is one goal that one person can carry through to working, testable behaviour.
