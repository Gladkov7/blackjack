package ru.student.blackjack.model;
/** Dealer's hand and fixed drawing rule. */
public final class Dealer {
    private final Hand hand = new Hand();
    public Hand hand(){return hand;}
    public boolean mustHit(){return hand.value()<17;}
}