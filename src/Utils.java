import java.util.Scanner;

public class Utils {

    public static String[] splitString(String input, String delimiter, int length) {
        Scanner scanner = new Scanner(input);
        scanner.useDelimiter(delimiter);

        String[] output = new String[length];

        for (int i = 0; i < length; i++) { // Ensure the split string matches the length passed
            output[i] = "";
        }

        for (int i = 0; i < length; i++) {
            if (scanner.hasNext()) {
                output[i] = scanner.next();
            }
        }

        return output;
    }

    public static void printSameRow(String[] strings, int padding, int length) {
        String[] lines = new String[length];

        // Fill with empty strings
        for (int i = 0; i < length; i++) {
            lines[i] = "";
        }

        for (int i = 0; i < strings.length; i++) {
            String s = strings[i];
            String[] split = splitString(s, "\n", length); // Split the string by new line

            for (int j = 0; j < split.length; j++) {
                // Add the split line of the current string to the combined line
                lines[j] = lines[j] + " ".repeat(padding) + split[j];
            }
        }

        for (int i = 0; i < lines.length; i++) {
            System.out.println(lines[i]);
        }
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {}
    }
}