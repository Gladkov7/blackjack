package ru.student.blackjack.model;
import java.util.*;
/** Mutable hand; exposes only an immutable card snapshot. */
public final class Hand {
    private final List<Card> cards = new ArrayList<>();
    public void add(Card card) { cards.add(Objects.requireNonNull(card)); }
    public Card removeLast() {
        if (cards.isEmpty()) throw new IllegalStateException("Hand is empty");
        return cards.remove(cards.size()-1);
    }
    public List<Card> cards() { return List.copyOf(cards); }
    public int size() { return cards.size(); }
    public boolean isEmpty() { return cards.isEmpty(); }
    public void clear() { cards.clear(); }
    public int value() {
        int total=0, aces=0;
        for (Card c: cards) { total += c.value(); if (c.rank()==Rank.ACE) aces++; }
        while (total>21 && aces>0) { total-=10; aces--; }
        return total;
    }
    public boolean isBust() { return value()>21; }
    public boolean isBlackjack() { return cards.size()==2 && value()==21; }
    public boolean isPair() { return cards.size()==2 && cards.get(0).rank()==cards.get(1).rank(); }
    @Override public String toString() { return cards + " (" + value() + ")"; }
}