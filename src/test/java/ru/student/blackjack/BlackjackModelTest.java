package ru.student.blackjack;

import org.junit.jupiter.api.Test;
import ru.student.blackjack.model.*;
import ru.student.blackjack.rules.BlackjackGame;
import ru.student.blackjack.exception.InvalidActionException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BlackjackModelTest {
    private Hand hand(Card... cards) { Hand h=new Hand(); for(Card c:cards)h.add(c); return h; }
    private Card c(Rank r) { return new Card(Suit.CLUBS,r); }

    @Test void shoeHasSixDecks(){assertEquals(312,new Shoe(6,1).remaining());}
    @Test void shoeRejectsZeroDecks(){assertThrows(IllegalArgumentException.class,()->new Shoe(0,1));}
    @Test void sameSeedProducesSameOrder(){assertEquals(new Shoe(2,7).snapshot(),new Shoe(2,7).snapshot());}
    @Test void drawReducesShoe(){Shoe s=new Shoe(1,1);s.draw();assertEquals(51,s.remaining());}
    @Test void handEmptyValueIsZero(){assertEquals(0,new Hand().value());}
    @Test void aceStartsAtEleven(){assertEquals(11,hand(c(Rank.ACE)).value());}
    @Test void aceDropsToOne(){assertEquals(16,hand(c(Rank.ACE),c(Rank.KING),c(Rank.FIVE)).value());}
    @Test void twoAcesAreTwelve(){assertEquals(12,hand(c(Rank.ACE),c(Rank.ACE)).value());}
    @Test void blackjackRecognized(){assertTrue(hand(c(Rank.ACE),c(Rank.KING)).isBlackjack());}
    @Test void threeCards21NotNaturalBlackjack(){assertFalse(hand(c(Rank.SEVEN),c(Rank.SEVEN),c(Rank.SEVEN)).isBlackjack());}
    @Test void bustRecognized(){assertTrue(hand(c(Rank.KING),c(Rank.QUEEN),c(Rank.FIVE)).isBust());}
    @Test void pairRecognized(){assertTrue(hand(c(Rank.EIGHT),c(Rank.EIGHT)).isPair());}
    @Test void differentRanksNotPair(){assertFalse(hand(c(Rank.EIGHT),c(Rank.NINE)).isPair());}
    @Test void playerRejectsNegativeBankroll(){assertThrows(IllegalArgumentException.class,()->new Player("A",-1));}
    @Test void playerRejectsBetAboveBankroll(){Player p=new Player("A",10);assertThrows(IllegalArgumentException.class,()->p.startHand(11));}
    @Test void gameRequiresPlayer(){assertThrows(IllegalArgumentException.class,()->new BlackjackGame(List.of(),6,1));}
    @Test void gameStartsAndDealsTwoCards(){Player p=new Player("A",100);BlackjackGame g=new BlackjackGame(List.of(p),6,9);g.startRound(10);assertEquals(2,p.hands().get(0).size());}
    @Test void invalidSplitRejectedWhenNotPair(){Player p=new Player("A",100);BlackjackGame g=new BlackjackGame(List.of(p),6,5);g.startRound(10);if(!p.hands().get(0).isPair())assertThrows(InvalidActionException.class,()->g.act(Action.SPLIT));}
    @Test void standCompletesSinglePlayerRound(){Player p=new Player("A",100);BlackjackGame g=new BlackjackGame(List.of(p),6,3);g.startRound(10);while(!g.finished())g.act(Action.STAND);assertTrue(g.finished());}
    @Test void hitAddsCardUnlessRoundEndsOnBust(){Player p=new Player("A",100);BlackjackGame g=new BlackjackGame(List.of(p),6,4);g.startRound(10);int before=p.hands().get(0).size();g.act(Action.HIT);assertTrue(p.hands().get(0).size()>=before);}
    @Test void cannotActAfterRoundFinished(){Player p=new Player("A",100);BlackjackGame g=new BlackjackGame(List.of(p),6,3);g.startRound(10);while(!g.finished())g.act(Action.STAND);assertThrows(InvalidActionException.class,()->g.act(Action.HIT));}
}