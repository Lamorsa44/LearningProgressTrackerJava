package tracker;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

public class SampleTest {
    @BeforeAll
    static void setUp() {
        var users = """
                John Doe johnd@email.net
                Jane Spark jspark@yahoo.com
                tres iea wasatres@daeam.com
                cuatro iea wasacuatro@daeam.com
                back
                """;
        perform(Command.ADD_STUDENT, users);

        var scores = """
                1 8 7 7 5
                1 7 6 9 7
                1 6 5 5 0
                2 8 0 8 6
                2 7 0 0 0
                2 9 0 0 5
                """;
        perform(Command.ADD_SCORE, scores);
    }

    @Test
    void TestStudentList() {
        perform(Command.LIST, "");
    }

    @Test
    void TestScoresList() {
        perform(Command.FIND, "1");
    }

    @Test
    void TestStatistics() {
        var yea = """
                java
                dsa
                databases
                spring
                back
                """;
        perform(Command.STATISTICS, yea);
    }

    @AfterAll
    static void tearDown() {
        perform(Command.EXIT, "");
    }

    static void perform(Command cmd, String input) {
        try (Scanner scanner = new Scanner(input)) {
            cmd.perform(scanner);
        }
    }
}
