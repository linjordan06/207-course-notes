# Chapter 3 exercises: Relationships between Classes

Answers to the written questions in
[§3.8 Exercises](../../03-relationships-between-classes.md#exercises).

## Question 1: from UML to Java

How each part of the [Account diagram](../../images/uml-accounts.png) maps to Java:

| In the diagram | In Java |
| --- | --- |
| *Account* in italics, `{abstract}` on `withdraw` | `abstract class Account` and `public abstract boolean withdraw(...)` |
| `#` before `balance` | `protected` |
| `-` before `overdraftLimit` and `rate` | `private` |
| `+` before the methods and constructor | `public` |
| Solid line, hollow triangle from `ChequingAccount` and `SavingsAccount` to `Account` | `extends Account` |
| Dashed line, hollow triangle from `SavingsAccount` to `InterestBearing` | `implements InterestBearing` |

```java
abstract class Account {
    protected double balance;

    public Account(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        // ...
    }

    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;

    public ChequingAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        // ...
    }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;

    public SavingsAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        // ...
    }

    @Override
    public void addInterest() {
        // ...
    }
}
```

The diagram doesn't show the two subclass constructors. `Account` has no
no-argument constructor, so each subclass must declare one that calls
`super(balance)`, or the code won't compile. Interface methods are implicitly
`public abstract`, so `addInterest` needs no modifiers in `InterestBearing`.
`SavingsAccount` must make it `public` when it implements it.

## Question 2: from Java to UML

The diagram is in
[plantuml/exercises/vehicles-uml-starter.puml](../../plantuml/exercises/vehicles-uml-starter.puml):

- `Vehicle` is an abstract class, with a protected `make` field and an abstract
  `maxSpeed()`.
- `Car <|-- ElectricCar` and `Vehicle <|-- Car` are generalizations: solid lines
  with hollow triangles, because `ElectricCar extends Car extends Vehicle`.
- `Chargeable <|.. ElectricCar` is a realization: a dashed line with a hollow
  triangle, because `ElectricCar implements Chargeable`.
- `ElectricCar` has a private `batteryLevel : int`. It overrides `maxSpeed()`
  and implements `charge()`.
