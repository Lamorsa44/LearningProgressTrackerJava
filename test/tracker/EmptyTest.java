package tracker;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

public class EmptyTest {

    @BeforeAll
    static void beforeAll() {
//        Nothing
    }

    @Test
    void emptyTest() {
        try (Scanner scanner = new Scanner("")) {
            Command.STATISTICS.perform(scanner);
        }
    }
}
