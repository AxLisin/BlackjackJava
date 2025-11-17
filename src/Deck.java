import java.util.Random;

public class Deck {
    public Card[] cards;
    public int currentIndex = 0;

    public static final char[] suits = {'H', 'D', 'C', 'S'}; // Heart, Diamond, Club, Spade
    public static final char[] ranks = {'A', '2', '3', '4', '5', '6', '7', '8', '9', 'T', 'J', 'Q', 'K'}; // T represents 10

    public Deck() {
        this.cards = defaultDeck();
    }

    // Create a 52 card deck with each card.
    public static Card[] defaultDeck() {
        Card[] newDeck = new Card[52];
        int cardIndex = 0;

        for (int i = 0; i < suits.length; i++) {
            for (int j = 0; j < ranks.length; j++) {
                newDeck[cardIndex] = new Card(suits[i], ranks[j]);
                cardIndex++;
            }
        }

        return newDeck;
    }

    // Fisher-Yates shuffle method
    public void shuffle() {
        Random rand = new Random();

        // Iterate from the last element down to the second element
        for (int i = cards.length - 1; i > 0; i--) {
            // Generate a random index j such that 0 <= j <= i
            int j = rand.nextInt(i + 1);

            // Swap arr[i] with arr[j]
            Card temp = cards[i];

            cards[i] = cards[j];
            cards[j] = temp;
        }

        currentIndex = 0; // Reset deck index to continue drawing from bottom
    }

    // Returns a card from the bottom of the deck
    public Card drawCard() {
        Card cardToDraw = cards[currentIndex];
        currentIndex++;

        if (currentIndex > cards.length) {
            System.out.println("Current index exceeds 52");
        }

        return cardToDraw;
    }

    public int getLength() {
        return cards.length - currentIndex;
    }

}