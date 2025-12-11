package tracker;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Learning Progress Tracker");

        try (Scanner sc = new Scanner(System.in)) {
            while (Command.isON() && sc.hasNextLine()) {
                Command.parse(sc.nextLine()).perform(sc);
            }
        }
    }
}
