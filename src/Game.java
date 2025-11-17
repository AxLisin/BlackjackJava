import java.util.Scanner;

public class Game {

    Scanner scanner = new Scanner(System.in);
    Deck deck = new Deck();

    Card[] houseCards = new Card[10];
    Card[] playerCards = new Card[10];

    private boolean playerDone = false;
    private int money = 100;
    private int playerBet = -1;
    private int rerollAmount = 0;

    private static final int rerollMinRolls = 8;
    private static final int rerollMaxRolls = 14;

    public Game() {}

    private void resetVariables() {
        playerDone = false;

        houseCards = new Card[10];
        playerCards = new Card[10];

        deck.shuffle();
    }

    public int getPlayerBet() {
        int bet = -1;

        while (bet == -1) {
            System.out.println("Current Money: " + money + "$");
            System.out.print("How much would you like to bet: ");

            if (scanner.hasNextInt()) {
                Utils.clearScreen();
                bet = scanner.nextInt();

                if (bet > money) {
                    System.out.println("You can't bet more than you have\n");
                    bet = -1;
                } else if (bet <= 0) {
                    System.out.println("You can't bet nothing\n");
                    bet = -1;
                }
            } else if (scanner.hasNextDouble()) {
                Utils.clearScreen();

                System.out.println("You have to bet an even amount\n");
                scanner.next();
            } else {
                Utils.clearScreen();
                scanner.next();
            }
        }

        Utils.clearScreen();

        System.out.println("You bet " + bet + "$");
        System.out.println("\nDealing cards...");

        Utils.sleep(1500);
        Utils.clearScreen();

        return bet;
    }

    public void startGame() {
        playerBet = getPlayerBet();

        money -= playerBet;
        rerollAmount = (int) Math.ceil(money / 2.0); // Ensure it is rounded up

        resetVariables();
        dealCards();

        doAction(); // Player input
        playerDone = true; // Display house hand value in output

        Utils.clearScreen();
        printCards();

        int playerValue = getPlayerValue();
        int houseValue = getHouseValue();

        if (playerValue <= 21 && playerValue >= houseValue) { // House plays
            drawHouseCards();  // House plays
            houseValue = getHouseValue();

            if (houseValue == playerValue || (houseValue > 21 && playerValue > 21)) {
                System.out.println("Push — No Winners"); // Tie or house and player over 21
            } else if (houseValue > playerValue && houseValue <= 21 ) {
                System.out.println("House Wins");
                loseGame();
            } else if (playerValue <= 21 ) {
                System.out.println("You Win!");
                winGame();
            } else {
                System.out.println("Somehow nobody won"); // This should never occur
            }

        } else {
            revealHouseCard();
            System.out.println("House Wins");
            loseGame();
        }

        System.out.println("You now have " + money + "$");
        Utils.sleep(1500);

        if (money == 0) {
            System.out.println("\nYou went broke");
            return;
        }

        System.out.print("\nEnter to continue playing ");
        scanner.nextLine(); // Wait for input to play again

        Utils.clearScreen();
        startGame();
    }

    // We already take away money at the start of the game / right after the bet
    private void loseGame() {
        // money -= playerBet;
    }
    private void winGame() {
        money += (playerBet * 2);
    }

    private void revealHouseCard() {
        houseCards[1].showCard(); // Show the second (hidden) card
        Utils.clearScreen();
        printCards();
    }

    private void drawHouseCards() {
        revealHouseCard();

        int houseValue = getHouseValue();
        int playerValue = getPlayerValue();

        while (houseValue < 17 || (houseValue < playerValue && playerValue <= 21)) { // Draw until 17 points or try and get higher than the player

            Utils.sleep(750);

            addHouseCard(deck.drawCard());

            Utils.clearScreen();
            printCards();

            houseValue = getHouseValue();
            playerValue = getPlayerValue();
        }
    }

    private void promptReroll() {
        if (rerollAmount > money) {
            System.out.println("You don't have enough money to re-roll");

            Utils.sleep(1500);

            return;
        }
        if (rerollAmount == 0) {
            System.out.println("You need to have some money to re-roll");

            Utils.sleep(1500);

            return;
        }

        money -= rerollAmount;
        Utils.clearScreen();

        String cardList = "";
        int maxIndex = 0;

        for (int i=0; i < playerCards.length; i++) {
            if (playerCards[i] != null) {
                if (i != 0) {
                    cardList += ", ";
                }

                cardList += playerCards[i].getId() + " (" + (i + 1) + ")";
                maxIndex += 1;
            }
        }

        int cardIndex = -1;
        while (cardIndex == -1) {
            printCards();
            System.out.println("Select a card to re-roll:\n" + cardList);

            if (scanner.hasNextInt()) {
                cardIndex = scanner.nextInt();

                if (cardIndex > maxIndex || cardIndex < 1) {
                    System.out.println("Invalid card number\n");
                    Utils.clearScreen();

                    cardIndex = -1;
                }
            } else {
                scanner.next();
                Utils.clearScreen();
            }
        }

        String originalCard = new String(playerCards[cardIndex-1].getId());

        int amtRolls = (int) Math.ceil(Math.random() * (rerollMaxRolls - rerollMinRolls)) + rerollMinRolls;
        for (int i=0; i < amtRolls; i++) {
            playerCards[cardIndex-1] = deck.drawCard();

            Utils.clearScreen();

            printCards();
            System.out.println("Re-rolling your " + originalCard + " " + ".".repeat((i % 3) + 1));

            Utils.sleep(250);
        }

        Utils.sleep(2000);
    }

    private void doAction() {
        Utils.clearScreen();
        printCards();

        System.out.println("Current money: " + money + "$");
        System.out.print("Hit, Stand, Double Down, or Reroll (" + rerollAmount + "$): ");
        String action = scanner.nextLine().toLowerCase();

        if (!action.equals("hit") && !action.equals("stand") && !action.equals("double down") && !action.equals("reroll")) {
            doAction(); // Invalid input so re-prompt user
        }

        if (action.equals("double down")) {
            int remainingMoney = money - playerBet;
            int extraBet = Math.min(playerBet, remainingMoney);

            System.out.println("Doubled down. Bet " + playerBet + " ⇒ " + (playerBet + extraBet));
            playerBet += extraBet;

            Utils.sleep(1250);

            doAction();
        } else if (action.equals("hit")) {
            addPlayerCard(deck.drawCard());

            if (getPlayerValue() >= 21 ) {
                return; // Player lost (greater than 21) / won (when equals 21) so exit loop
            }

            doAction(); // Repeat loop until player stands
        } else if (action.equals("reroll")) {
            promptReroll();

            if (getPlayerValue() >= 21) {
                return;
            }

            doAction();
        } else {
            return; // Player stands so play out rest of game
        }
    }

    private void printCards() {
        int houseValue = getHouseValue();
        int playerValue = getPlayerValue();

        if (!playerDone) {
            System.out.println("House Cards: ");
        } else {
            System.out.println("House Cards (" + houseValue +  "): ");
        }

        Utils.printSameRow(cardsToStrings(houseCards), 2, 6);

        System.out.println("Your Cards (" + playerValue +  "): ");
        Utils.printSameRow(cardsToStrings(playerCards), 2, 6);
    }

    private static void addCard(Card[] container, Card toAdd) {
        for (int i=0; i < container.length; i++) {
            if (container[i] == null) {
                container[i] = toAdd;
                return;
            }
        }
    }

    private String[] cardsToStrings(Card[] cards) {
        String[] output = new String[cards.length];
        for (int i=0; i < cards.length; i++) {
            if (cards[i] != null) {
                output[i] = cards[i].toString();
            } else {
                output[i] = "";
            }
        }
        return output;
    }

    private void addHouseCard(Card toAdd) {
        Game.addCard(houseCards, toAdd);
    }
    private void addPlayerCard(Card toAdd) {
        Game.addCard(playerCards, toAdd);
    }

    private int getHandValue(Card[] hand) {
        Card[] aces = new Card[10];
        int currentValue = 0;

        for (int i=0; i < hand.length; i++) {
            if (hand[i] != null) {
                if (hand[i].rank != 'A') { // Handle aces at the end
                    currentValue += hand[i].getValue();
                } else {
                    Game.addCard(aces, hand[i]);
                }
            }
        }

        int ifAllAces = 0; // Get the value of aces if they were all to equal 11
        for (int i=0; i < aces.length; i++) {
            if (aces[i] == null) {
                continue;
            }
            ifAllAces += 11;
        }

        for (int i=0; i < aces.length; i++) {
            if (aces[i] == null) {
                continue;
            }

            if (ifAllAces > 21) {
                currentValue += 1;
            } else if (currentValue + 11 > 21) {
                currentValue += 1; // Add 1 if 11 will bust
            } else {
                currentValue += 11; // Add 11 if possible
            }
        }

        return currentValue;
    }

    private int getHouseValue() {
        return getHandValue(houseCards);
    }

    private int getPlayerValue() {
        return getHandValue(playerCards);
    }

    private void dealCards() {
        System.out.println("Dealing cards...");
        addHouseCard(deck.drawCard());
        printCards();

        Utils.sleep(750);
        Utils.clearScreen();

        System.out.println("Dealing cards...");
        addPlayerCard(deck.drawCard());
        printCards();

        Utils.sleep(750);
        Utils.clearScreen();

        System.out.println("Dealing cards...");
        addHouseCard(deck.drawCard().asHidden());
        printCards();

        Utils.sleep(750);
        Utils.clearScreen();

        System.out.println("Dealing cards...");
        addPlayerCard(deck.drawCard());
        printCards();

        Utils.sleep(300);
    }
}