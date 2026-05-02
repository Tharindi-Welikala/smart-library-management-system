package domain;

import java.util.*;
import notify.NotificationService;

public class User implements Observer {
    private final String userId;
    private final String name;
    private final String email;
    private final String contact;
    private final MembershipType membershipType;
    private final List<BorrowRecord> borrowed = new ArrayList<>();

    public User(String id, String name, String email, String contact, MembershipType m) {
        this.userId = id;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.membershipType = m;
    }

    public static class UserBuilder {
        private String id;
        private String name;
        private String email;
        private String contact;
        private MembershipType membershipType = MembershipType.STUDENT;

        public UserBuilder setId(String id) {
            this.id = id;
            return this;
        }

        public UserBuilder setName(String name) {
            this.name = name;
            return this;
        }

        public UserBuilder setEmail(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder setContact(String contact) {
            this.contact = contact;
            return this;
        }

        public UserBuilder setMembershipType(MembershipType m) {
            this.membershipType = m;
            return this;
        }

        public User build() {
            return new User(this.id, this.name, this.email, this.contact, this.membershipType);
        }
    
        
    }

    public void addBorrowRecord(BorrowRecord r) { borrowed.add(r); }

    public boolean removeBorrowRecord(BorrowRecord r) {
        return borrowed.remove(r);
    }

    public List<BorrowRecord> getBorrowed() { return Collections.unmodifiableList(borrowed); }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContact() { return contact; }
    public MembershipType getMembershipType() { return membershipType; }

    @Override
    public void update(String topic, String message) {
        NotificationService.logStatic(
                "Notify[" + userId + "] " + topic + " -> " + message
        );
    }

    @Override
    public String toString() {
        return "["+userId+"] " + name + " | Type=" + membershipType + " | Borrowed=" + borrowed.size();
    }
}
