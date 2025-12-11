package tracker.entity;

import tracker.UserMemManager;
import tracker.exception.NoIdFound;
import tracker.exception.ScoreFormatException;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalLong;
import java.util.stream.Stream;

import static tracker.entity.Score.Course.*;

public record Score(Long studentId, int java, int dsa,
                    int database, int spring) {
    public enum Course implements Comparator<Course> {
        JAVA("Java", 600),
        DSA("DSA", 400),
        DATABASES("Databases", 480),
        SPRING("Spring", 550),
        NONE("n/a", 0);

        private final String name;
        private final int maxPoints;

        Course(String course, int maxPoints) {
            this.name = course;
            this.maxPoints = maxPoints;
        }

        public String formatPoints(Score score) {
            int points = getPoints(score);
            if (points == 0) {
                return null;
            }

            return "%d %d %.1f%%".formatted(score.studentId, points,
                    (float) points / maxPoints * 100L);
        }

        public String certificate(DeamUser user) {
            return """
                    To: %s
                    Re: Your Learning Progress
                    Hello, %s %s! You have accomplished our %s course!
                    """.formatted(user.getEmail(), user.getFirstName(),
                    user.getLastName(), getName());
        }

        public static Course parse(String s) {
            return switch (s.toUpperCase()) {
                case "JAVA" -> JAVA;
                case "DSA" -> DSA;
                case "DATABASES" -> DATABASES;
                case "SPRING" -> SPRING;
                default -> NONE;
            };
        }

        public int getPoints(Score score) {
            return switch (this) {
                case JAVA -> score.java();
                case DSA -> score.dsa();
                case DATABASES -> score.database();
                case SPRING -> score.spring();
                default -> 0;
            };
        }

        public String getName() {
            return name;
        }

        public int getMaxPoints() {
            return maxPoints;
        }


        @Override
        public int compare(Course course, Course t1) {
            return Integer.compare(course.ordinal(), t1.ordinal());
        }
    }

    public Score {
        if (!Stream.of(java, dsa, database, spring).allMatch(i -> i >= 0)) {
            throw new ScoreFormatException();
        }
    }

    public Score add(Score score) {
        return new Score(studentId == null ? score.studentId : studentId,
                java + score.java(),
                dsa + score.dsa(),
                database + score.database(),
                spring + score.spring()
        );
    }

    public Map<Course, Integer> scores() {
        return Map.of(
                JAVA, java,
                DSA, dsa,
                DATABASES, database,
                SPRING, spring);
    }

    public static Score parse(String[] split, UserMemManager manager) {
        try {
            long studentId1 = 0;
            try {
                studentId1 = OptionalLong.of(Long.parseLong(split[0]))
                        .orElseThrow(() -> new NoIdFound(split[0]));
            } catch (RuntimeException e) {
                throw new NoIdFound(split[0]);
            }

            manager.verifyId(studentId1);

            Integer[] shorts = Arrays.stream(split).skip(1)
                    .map(Integer::parseInt)
                    .toArray(Integer[]::new);

            return new Score(studentId1, shorts[0],
                    shorts[1], shorts[2], shorts[3]);
        } catch (RuntimeException e) {
            throw switch (e) {
                case NoIdFound a -> a;
                case NumberFormatException a -> new ScoreFormatException();
                default -> throw e;
            };
        }
    }

    @Override
    public String toString() {
        return "%d points: Java=%d; DSA=%d; Databases=%d; Spring=%d"
                .formatted(studentId, java, dsa, database, spring);
    }
}
