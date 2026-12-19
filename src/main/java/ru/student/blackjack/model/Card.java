package ru.student.blackjack.model;
import java.util.Objects;
/** Immutable playing card. */
public record Card(Suit suit, Rank rank) {
    public Card {
        Objects.requireNonNull(suit, "suit");
        Objects.requireNonNull(rank, "rank");
    }
    public int value() { return rank.getValue(); }
    @Override public String toString() { return rank + " OF " + suit; }
}