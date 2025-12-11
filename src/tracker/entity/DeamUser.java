package tracker.entity;

import tracker.Command;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class DeamUser {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Score score;

    public DeamUser() {}
    public DeamUser(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    public DeamUser(Long id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    {this.score = new Score(null, 0, 0, 0, 0);}

    public static DeamUser parse(String line) {
        if (line.isBlank()) {
            throw new IllegalArgumentException("Incorrect credentials.");
        }

        List<String> strings = Arrays.stream(line.split("\\s+")).toList();
        String firstName = strings.getFirst();

        if (Command.isBack(firstName)) {
            throw new IllegalStateException();
        }

        if (strings.size() <= 2) {
            throw new IllegalArgumentException("Incorrect credentials.");
        }

        Predicate<? super String> validName = s ->
                s.matches("[A-z]+[A-z'-]*[A-z]$");
        Predicate<? super String> validAdjacent = s ->
                !s.matches("\\w*[-']{2,}\\w*");


        if (!(validName.test(firstName) && validAdjacent.test(firstName))) {
            throw new IllegalArgumentException("Incorrect first name.");
        }

        List<String> lastNames = strings.stream().skip(1).limit(strings.size() - 2).toList();
        if (!(lastNames.stream().allMatch(validName) &&
        lastNames.stream().allMatch(validAdjacent))) {
            throw new IllegalArgumentException("Incorrect last name.");
        }

        String email = strings.getLast();
        if (!email.matches("[\\w.]+@[\\w.]+\\.\\w+")) {
            throw new IllegalArgumentException("Incorrect email.");
        }

        return new DeamUser(firstName, String.join(" ", lastNames), email);
    }

    public static DeamUser parse(String line, Long aLong) {
        DeamUser deamUser = parse(line);
        deamUser.setId(aLong);
        return deamUser;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Score getScore() {
        return score;
    }

    public void setScore(Score score) {
        this.score = this.score == null ? score :
                this.score.add(score);
    }

    @Override
    public String toString() {
        return """
                Id: %s
                First Name: %s
                Last Name: %s
                Email: %s
                """.formatted(id, firstName, lastName, email);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (!(obj instanceof DeamUser user)) return false;
        return user.email.equals(this.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }
}
