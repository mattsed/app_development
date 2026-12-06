package at.mci.userinterface.auth;

/** A logged-in club member. Holds no password. */
public final class User {

    private final String memberNumber;
    private final String name;
    private final String email;

    public User(String memberNumber, String name, String email) {
        this.memberNumber = memberNumber;
        this.name = name;
        this.email = email;
    }

    public String getMemberNumber() {
        return memberNumber;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
