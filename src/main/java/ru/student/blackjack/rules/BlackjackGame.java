package ru.student.blackjack.rules;

import ru.student.blackjack.exception.InvalidActionException;
import ru.student.blackjack.model.*;
import java.util.*;

/**
 * Blackjack round mechanics. This class contains no console output.
 * Money is represented in whole units; a 3:2 blackjack payout is returned as
 * original stake plus 1.5 times stake, rounded down to a whole unit.
 */
public final class BlackjackGame {
    private final Shoe shoe;
    private final List<Player> players;
    private final Dealer dealer = new Dealer();
    private final boolean dealerHitsSoft17;
    private final boolean insuranceAllowed;
    private boolean insuranceOffered;
    private boolean insuranceTaken;
    private boolean started;
    private boolean finished;
    private int activePlayer;
    private int activeHand;

    public BlackjackGame(List<Player> players, int deckCount, long seed) {
        this(players, deckCount, seed, false, true);
    }
    public BlackjackGame(List<Player> players, int deckCount, long seed,
                         boolean dealerHitsSoft17, boolean insuranceAllowed) {
        if (players==null || players.isEmpty()) throw new IllegalArgumentException("At least one player is required");
        if (players.stream().anyMatch(Objects::isNull)) throw new IllegalArgumentException("Null player");
        this.players=List.copyOf(players); this.shoe=new Shoe(deckCount,seed);
        this.dealerHitsSoft17=dealerHitsSoft17; this.insuranceAllowed=insuranceAllowed;
    }
    public void startRound(int betEach) {
        if (started && !finished) throw new IllegalStateException("Round already active");
        if (betEach<=0) throw new IllegalArgumentException("Bet must be positive");
        for (Player p:players) if (p.bankroll()<betEach) throw new IllegalArgumentException("Insufficient bankroll: "+p.name());
        dealer.hand().clear();
        for (Player p:players) { 
            // New round uses fresh player objects in this simple engine; old hand state is not reused.
            if (!p.hands().isEmpty()) throw new IllegalStateException("Create a new Player for each round");
            p.startHand(betEach);
        }
        for (Player p:players) p.hands().get(0).add(shoe.draw());
        dealer.hand().add(shoe.draw());
        for (Player p:players) p.hands().get(0).add(shoe.draw());
        dealer.hand().add(shoe.draw());
        started=true; finished=false; activePlayer=0; activeHand=0;
        insuranceOffered=insuranceAllowed && dealer.hand().cards().get(0).rank()==Rank.ACE;
        insuranceTaken=false;
        advancePastNaturals();
    }
    private void advancePastNaturals() {
        while (activePlayer<players.size()) {
            Player p=players.get(activePlayer);
            if (!p.hands().get(activeHand).isBlackjack()) return;
            advanceHand();
        }
    }
    public boolean insuranceOffered(){return insuranceOffered;}
    public void takeInsurance(int amount) {
        ensureActive();
        if (!insuranceOffered || insuranceTaken) throw new InvalidActionException("Insurance is not available");
        Player p=players.get(activePlayer);
        if (amount<=0 || amount>p.bankroll()) throw new InvalidActionException("Invalid insurance amount");
        p.debit(amount);
        insuranceTaken=true;
        insuranceWager=amount;
    }
    private int insuranceWager;
    public void act(Action action) {
        ensureActive(); Objects.requireNonNull(action);
        Player p=players.get(activePlayer); Hand h=p.hands().get(activeHand);
        switch(action) {
            case HIT -> { h.add(shoe.draw()); if(h.isBust()) advanceHand(); }
            case STAND -> advanceHand();
            case DOUBLE -> {
                if(h.size()!=2 || p.bankroll()<p.bet(activeHand)) throw new InvalidActionException("Double requires two cards and funds equal to the current bet");
                int extra=p.bet(activeHand);
                p.debit(extra);
                p.markDoubled(activeHand); h.add(shoe.draw()); advanceHand();
            }
            case SPLIT -> splitCurrentHand(p,h);
            case SURRENDER -> {
                if(h.size()!=2 || p.doubled(activeHand)) throw new InvalidActionException("Surrender is allowed only on the first two cards");
                p.markSurrendered(activeHand); advanceHand();
            }
        }
    }
    private void splitCurrentHand(Player p, Hand h) {
        if(!h.isPair()) throw new InvalidActionException("Split requires a pair");
        int wager=p.bet(activeHand);
        if(p.bankroll()<wager) throw new InvalidActionException("Insufficient funds to split");
        Card second=h.removeLast();
        Hand split=new Hand(); split.add(second);
        p.addHandFromSplit(wager,split);
        h.add(shoe.draw()); split.add(shoe.draw());
    }
    private void advanceHand() {
        Player p=players.get(activePlayer);
        if(activeHand+1<p.hands().size()) activeHand++;
        else {activePlayer++; activeHand=0;}
        if(activePlayer>=players.size()) playDealer();
        else advancePastNaturals();
    }
    private void playDealer() {
        boolean anyLive=players.stream().flatMap(p->p.hands().stream())
                .anyMatch(h->!h.isBust());
        if(anyLive) while(dealer.mustHit() || (dealerHitsSoft17 && dealer.hand().value()==17 && isSoft(dealer.hand())))
            dealer.hand().add(shoe.draw());
        settle();
    }
    private boolean isSoft(Hand h) {
        int raw=h.cards().stream().mapToInt(Card::value).sum();
        return raw!=h.value();
    }
    private void settle() {
        for(Player p:players) for(int i=0;i<p.hands().size();i++) {
            Hand h=p.hands().get(i); int bet=p.bet(i);
            if(p.surrendered(i)) {p.credit(bet/2); continue;}
            if(h.isBust()) continue;
            if(h.isBlackjack() && !dealer.hand().isBlackjack()) p.credit(bet + (bet*3)/2);
            else if(dealer.hand().isBust() || h.value()>dealer.hand().value()) p.credit(bet*2);
            else if(h.value()==dealer.hand().value()) p.credit(bet);
        }
        if(insuranceTaken && dealer.hand().isBlackjack()) players.get(0).credit(insuranceWager*3);
        finished=true;
    }
    public boolean finished(){return finished;}
    public Player currentPlayer(){ensureActive(); return players.get(activePlayer);}
    public int currentHandIndex(){return activeHand;}
    public Dealer dealer(){return dealer;}
    public List<Player> players(){return players;}
    public int cardsRemaining(){return shoe.remaining();}
    private void ensureActive(){if(!started || finished || activePlayer>=players.size()) throw new InvalidActionException("No active player hand");}
}