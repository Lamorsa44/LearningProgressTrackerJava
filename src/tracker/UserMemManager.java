package tracker;

import tracker.entity.DeamUser;
import tracker.entity.Score;
import tracker.exception.EmailTakenException;
import tracker.exception.NoIdFound;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

public class UserMemManager {
    private final List<DeamUser> users = new ArrayList<>();
    private final Map<DeamUser, List<Score.Course>> userCoursesCompleted = new HashMap<>();
    private final AtomicLong counter = new AtomicLong(0);

    public void saveUser(String line) {
        DeamUser deamUser = DeamUser.parse(line, counter.getAndIncrement());
        if (getUsers().stream().map(DeamUser::getEmail).anyMatch(deamUser.getEmail()::equals)) {
            throw new EmailTakenException();
        }
        users.add(deamUser);
    }

    public List<DeamUser> getUsers() {
        return users;
    }

    public DeamUser getUser(Long id) throws IllegalArgumentException {
        try {
            return users.stream().filter(deamUser -> deamUser.getId().equals(id))
                    .findFirst().orElseThrow(() -> new NoIdFound(id));
        } catch (RuntimeException e) {
            throw new NoIdFound(id);
        }
    }

    public void updateUser(DeamUser deamUser) {
        verifyId(deamUser.getId());
        users.remove(deamUser);
        users.add(deamUser);
    }

    public void verifyId(Long id) {
        if (getUsers().stream().map(DeamUser::getId).noneMatch(id::equals)) {
            throw new NoIdFound(id);
        }
    }

    public void shutdown() {
//        emf.close();
    }

//    Diavlo

    public Map<Score.Course, Long> getStudentsPerCourse() {
        return getUsers().stream()
                .map(DeamUser::getScore)
                .map(Score::scores)
                .flatMap(map -> map.entrySet().stream())
                .filter(entry -> entry.getValue() > 0)
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.counting()));
    }

    public Map<Score.Course, Integer> getPointsPerCourse() {
        return getUsers().stream()
                .map(DeamUser::getScore)
                .map(Score::scores)
                .flatMap(map -> map.entrySet().stream())
                .filter(entry -> entry.getValue() > 0)
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.summingInt(Map.Entry::getValue)));
    }

    public String mostPopularCourse() {
        Map<Score.Course, Long> map = getStudentsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .sorted()
                .map(Score.Course::getName)
                .collect(Collectors.joining(", "));
    }

    public String leastPopularCourse() {
        Map<Score.Course, Long> map = getStudentsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        Map.Entry<Score.Course, Long> entry = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .reduce(Map.entry(Score.Course.NONE, 0L),
                        (e1, e2) -> e1.getValue() < e2.getValue() ? e1 : e2);
        return entry.getValue() == 0 ? Score.Course.NONE.getName() : entry.getKey().getName();
    }

    public String highestActivityCourse() {
        Map<Score.Course, Long> map = getStudentsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        return map.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry<Score.Course, Long>::getValue)
                        .reversed().thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getKey)
                .map(Score.Course::getName)
                .collect(Collectors.joining(", "));
    }

    public String lowestActivityCourse() {
        Map<Score.Course, Long> map = getStudentsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        return map.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry<Score.Course, Long>::getValue)
                        .thenComparing(Map.Entry::getKey))
                .reduce(Map.entry(Score.Course.NONE, 0L),
                        (e1, e2) -> e1.getValue() < e2.getValue() ? e1 : e2)
                .getKey().getName();
    }

    public String easiestCourse() {
        Map<Score.Course, Integer> map = getPointsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        return map.entrySet().stream()
                .map(entry -> Map.entry(entry.getKey(),
                        entry.getValue() / entry.getKey().getMaxPoints()))
                .min(Comparator.comparing(Map.Entry<Score.Course, Integer>::getValue)
                        .thenComparing(Map.Entry::getKey))
                .orElse(Map.entry(Score.Course.NONE, 0)).getKey().getName();
    }

    public String hardestCourse() {
        Map<Score.Course, Integer> map = getPointsPerCourse();
        if (map.isEmpty()) {
            return Score.Course.NONE.getName();
        }
        return map.entrySet().stream()
                .map(entry -> Map.entry(entry.getKey(),
                        entry.getValue() / entry.getKey().getMaxPoints()))
                .max(Comparator.comparing(Map.Entry<Score.Course, Integer>::getValue)
                        .thenComparing(Map.Entry::getKey))
                .orElse(Map.entry(Score.Course.NONE, 0)).getKey().getName();
    }

//    Notify

    public Map<DeamUser, List<Score.Course>> getNotNotifiedUsers() {
        return getUsers().stream()
                .collect(Collectors.toMap(Function.identity(),
                        user -> user.getScore().scores().entrySet().stream()
                                .filter(e -> e.getValue() >= e.getKey().getMaxPoints())
                                .filter(e -> !userCoursesCompleted.containsKey(user) ||
                                        !userCoursesCompleted.get(user).contains(e.getKey()))
                                .map(Map.Entry::getKey)
                                .sorted()
                                .toList()));
    }

    public void addToNotifiedUsers(Map<DeamUser, List<Score.Course>> map) {
        userCoursesCompleted.putAll(map);
    }
}
