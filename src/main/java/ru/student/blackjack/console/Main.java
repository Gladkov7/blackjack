package ru.student.blackjack.console;

import ru.student.blackjack.model.*;
import ru.student.blackjack.rules.BlackjackGame;
import java.util.*;

/** Console adapter; game rules remain in the model/rules layer. */
public final class Main {
    private Main() {}
    public static void main(String[] args) {
        Scanner in=new Scanner(System.in);
        System.out.println("=== BLACKJACK ===");
        System.out.print("Player name: ");
        String name=in.nextLine().trim();
        if(name.isBlank()) name="Player";
        System.out.print("Bankroll: ");
        int bankroll=readPositive(in);
        System.out.print("Bet: ");
        int bet=readPositive(in);
        BlackjackGame game=new BlackjackGame(List.of(new Player(name,bankroll)),6,20261219L);
        game.startRound(bet);
        Player player=game.players().get(0);
        while(!game.finished()) {
            Hand hand=player.hands().get(game.currentHandIndex());
            System.out.println("\\n"+player.name()+" hand "+(game.currentHandIndex()+1)+": "+hand);
            System.out.println("Dealer shows: "+game.dealer().hand().cards().get(0));
            System.out.print("Action [h=hit, s=stand, d=double, p=split, r=surrender]: ");
            String choice=in.nextLine().trim().toLowerCase(Locale.ROOT);
            try {
                switch(choice) {
                    case "h" -> game.act(Action.HIT);
                    case "s" -> game.act(Action.STAND);
                    case "d" -> game.act(Action.DOUBLE);
                    case "p" -> game.act(Action.SPLIT);
                    case "r" -> game.act(Action.SURRENDER);
                    default -> System.out.println("Unknown action.");
                }
            } catch(RuntimeException ex) { System.out.println("Action rejected: "+ex.getMessage()); }
        }
        System.out.println("\\nDealer: "+game.dealer().hand());
        for(int i=0;i<player.hands().size();i++)
            System.out.println("Hand "+(i+1)+": "+player.hands().get(i)+"; bet="+player.bet(i));
        System.out.println("Bankroll after round: "+player.bankroll());
    }
    private static int readPositive(Scanner in) {
        while (true) {
            System.out.print("Enter a positive whole number: ");
            try {
                int number = Integer.parseInt(in.nextLine().trim());
                if (number > 0) return number;
            } catch (NumberFormatException ignored) {
                // Ask again when the input is not an integer.
            }
        }
    }
}