public class Card {
    private boolean hidden = false;

    public char suit;
    public char rank;

    public static final int width = 8;
    public static final int height = 6;

    static final String[] icons = {"♥", "♦", "♠", "♣"};

    public Card(char suit, char rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Card asHidden() {
        this.hidden = true;
        return this;
    }

    public void showCard() {
        this.hidden = false;
    }

    public String getIcon() {
        if (suit == 'H') {
            return icons[0];
        } else if (suit == 'D') {
            return icons[1];
        } else if (suit == 'S') {
            return icons[2];
        } else if (suit == 'C') {
            return icons[3];
        } else {
            return "?";
        }
    }

    // Ace returns -1 for calculation later since it can equal 1 or 11
    public int getValue() {
        if (rank == 'J' || rank == 'Q' || rank == 'K' || rank == 'T') {
            return 10;
        } else if (rank == 'A') {
            return -1;
        } else {
            return Integer.parseInt(rank + ""); // Get value of number card
        }
    }

    public String getId() {
        String rankDisplay;

        if (rank == 'T') {
            rankDisplay = "10";
        } else {
            rankDisplay = "" + rank;
        }

        return getIcon() + rankDisplay;
    }

    @Override
    public String toString() {
        if (hidden) {
            return """
            ╔╦╦╦╦╦╦╗
            ║║║║║║║║
            ║║║║║║║║
            ║║║║║║║║
            ║║║║║║║║
            ╚╩╩╩╩╩╩╝
            """;
        }

        String id = getId();

        return """
                ╔══════╗""" +
                "\n║ " + id + " ".repeat(5 - id.length())  + "║\n" +
                """
                   ║      ║
                   ║      ║
                   ║      ║
                   ╚══════╝""";
    }

}