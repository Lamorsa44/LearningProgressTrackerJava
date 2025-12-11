package tracker;

import tracker.entity.DeamUser;
import tracker.entity.Score;

import java.util.*;

public enum Command {
    EXIT,
    BLANK,
    BACK,
    LIST,
    FIND,
    STATISTICS,
    NOTIFY,
    ADD_STUDENT,
    ADD_SCORE,
    UNKNOWN;

    public static Command parse(String command) {
        return switch (command.toUpperCase()) {
            case "EXIT" -> EXIT;
            case String s when s.isBlank() -> BLANK;
            case "BACK" -> BACK;
            case "LIST" -> LIST;
            case "FIND" -> FIND;
            case "STATISTICS" -> STATISTICS;
            case "NOTIFY" -> NOTIFY;
            case "ADD STUDENTS" -> ADD_STUDENT;
            case "ADD POINTS" -> ADD_SCORE;
            default -> UNKNOWN;
        };
    }

    private static boolean ON = true;
    private static final UserMemManager userMemManager = new UserMemManager();

    public void perform(Scanner sc) {
        switch (this) {
            case EXIT -> {
                System.out.println("Bye!");
                userMemManager.shutdown();
                ON = false;
            }
            case BLANK -> System.out.println("No input.");
            case BACK -> System.out.println("Enter 'exit' to exit the program.");
            case LIST -> {
                List<DeamUser> deamUsers = userMemManager.getUsers();
                if (deamUsers.isEmpty()) {
                    System.out.println("No students found.");
                } else {
                    System.out.println("Students:");
                    deamUsers.stream().map(DeamUser::getId)
                            .forEachOrdered(System.out::println);
                }
            }
            case FIND -> {
                System.out.println("Enter an id or 'back' to return:");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine();
                    if (Command.isBack(s)) {
                        return;
                    }
                    try {
                        long id = Long.parseLong(s.trim());
                        System.out.println(userMemManager
                                .getUser(id)
                                .getScore());
                    } catch (NumberFormatException nfe) {
                        System.out.println("No student is found for id=" + s.trim());
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
            case STATISTICS -> {
                System.out.println("Type the name of a course to see details or 'back' to quit");
                System.out.println("""
                        Most popular: %s
                        Least popular: %s
                        Highest activity: %s
                        Lowest activity: %s
                        Easiest course: %s
                        Hardest course: %s
                        """.formatted(
                        userMemManager.mostPopularCourse(),
                        userMemManager.leastPopularCourse(),
                        userMemManager.highestActivityCourse(),
                        userMemManager.lowestActivityCourse(),
                        userMemManager.easiestCourse(),
                        userMemManager.hardestCourse()
                ));

                while (sc.hasNextLine()) {
                    String input = sc.nextLine();
                    if (Command.isBack(input)) {
                        return;
                    }

                    Score.Course course = Score.Course.parse(input);
                    String courseName = switch (course) {
                        case NONE -> "Unknown course.";
                        default -> course.getName();
                    };
                    System.out.printf("""
                            %s
                            id points completed
                            """, courseName);

                    userMemManager.getUsers().stream()
                            .map(DeamUser::getScore)
                            .sorted(Comparator.comparing(course::getPoints).reversed())
                            .map(course::formatPoints)
                            .filter(Objects::nonNull)
                            .forEachOrdered(System.out::println);
                }
            }
            case NOTIFY -> {
                Map<DeamUser, List<Score.Course>> deam =
                        userMemManager.getNotNotifiedUsers();

                deam.forEach((user, courses) ->
                        courses.forEach(course ->
                                System.out.print(course.certificate(user))));

                userMemManager.addToNotifiedUsers(deam);

                System.out.printf("Total %d students have been notified\n",
                        deam.entrySet().stream()
                                .filter(e -> !e.getValue().isEmpty())
                                .distinct().count());
            }
            case ADD_STUDENT -> {
                System.out.println("Enter student credentials or 'back' to return:");
                int studentsAdded = 0;
                while (sc.hasNextLine()) {
                    try {
                        userMemManager.saveUser(sc.nextLine().trim());
                        studentsAdded++;
                        System.out.println("The student has been added.");
                    } catch (IllegalStateException e) {
                        System.out.printf("Total %d students have been added.\n",
                                studentsAdded);
                        return;
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            case ADD_SCORE -> {
                System.out.println("Enter an id and points or 'back' to return:");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine();
                    if (Command.isBack(s)) {
                        return;
                    }
                    String[] split = s.trim().split("\\s+");
                    if (split.length != 5) {
                        System.out.println("Incorrect points format.");
                        continue;
                    }

                    try {
                        Score score = Score.parse(split, userMemManager);
                        DeamUser user = userMemManager.getUser(score.studentId());
                        user.setScore(score);
                        userMemManager.updateUser(user);
                        System.out.println("Points updated.");
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
            case UNKNOWN -> System.out.println("Unknown command!");
        }
    }

    public static boolean isBack(String string) {
        return string.equalsIgnoreCase("BACK");
    }

    public static boolean isON() {
        return ON;
    }
}
