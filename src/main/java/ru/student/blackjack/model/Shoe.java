package ru.student.blackjack.model;
import java.util.*;
/** Multi-deck shoe with deterministic shuffling for a supplied seed. */
public final class Shoe {
    private final List<Card> cards = new ArrayList<>();
    private final Random random;
    public Shoe(int deckCount, long seed) {
        if (deckCount < 1) throw new IllegalArgumentException("Deck count must be positive");
        random = new Random(seed);
        for (int d=0; d<deckCount; d++)
            for (Suit s : Suit.values()) for (Rank r : Rank.values()) cards.add(new Card(s,r));
        Collections.shuffle(cards, random);
    }
    public Card draw() {
        if (cards.isEmpty()) throw new IllegalStateException("Shoe is empty");
        return cards.remove(cards.size()-1);
    }
    public int remaining() { return cards.size(); }
    public List<Card> snapshot() { return List.copyOf(cards); }
}