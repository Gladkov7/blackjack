package ru.student.blackjack.model;
import java.util.*;
/** A player may own several hands after splitting. */
public final class Player {
    private final String name;
    private int bankroll;
    private final List<Hand> hands = new ArrayList<>();
    private final List<Integer> bets = new ArrayList<>();
    private final List<Boolean> surrendered = new ArrayList<>();
    private final List<Boolean> doubled = new ArrayList<>();
    public Player(String name, int bankroll) {
        if (name==null || name.isBlank()) throw new IllegalArgumentException("Player name is blank");
        if (bankroll<0) throw new IllegalArgumentException("Bankroll cannot be negative");
        this.name=name; this.bankroll=bankroll;
    }
    public String name(){return name;} public int bankroll(){return bankroll;}
    public List<Hand> hands(){return Collections.unmodifiableList(hands);}
    public int bet(int handIndex){return bets.get(handIndex);}
    public boolean surrendered(int i){return surrendered.get(i);}
    public boolean doubled(int i){return doubled.get(i);}
    public void startHand(int wager) {
        if (wager<=0 || wager>bankroll) throw new IllegalArgumentException("Invalid bet");
        bankroll-=wager; hands.add(new Hand()); bets.add(wager); surrendered.add(false); doubled.add(false);
    }
    public void addHandFromSplit(int wager, Hand hand) {
        if (wager<=0 || wager>bankroll) throw new IllegalArgumentException("Insufficient funds for split");
        bankroll-=wager; hands.add(hand); bets.add(wager); surrendered.add(false); doubled.add(false);
    }
    public void markSurrendered(int i){surrendered.set(i,true);}
    public void markDoubled(int i){doubled.set(i,true);}
    public void debit(int amount) {
        if (amount <= 0 || amount > bankroll) throw new IllegalArgumentException("Invalid debit");
        bankroll -= amount;
    }
    public void credit(int amount){if(amount<0) throw new IllegalArgumentException("Negative credit"); bankroll+=amount;}
}