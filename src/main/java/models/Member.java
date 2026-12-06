package models;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Member entity (Person 1)
 * A member has many fitness goals (1:N) and many health metric entries (1:N, weak entity)
 */
@Entity
@Table(name = "member")

public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Integer memberId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "phone", length = 20)
    private String phone;

    // 1:N Member -> FitnessGoal (lazy: only loaded when we ask for them)
    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FitnessGoal> goals = new ArrayList<>();

    // 1:N Member -> HealthMetric (identifying relationship: HealthMetric is a weak entity)
    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id.recordedAt DESC")
    private List<HealthMetric> metrics = new ArrayList<>();

    public Member() {}

    public Member(String firstName, String lastName, String email) {
        this(firstName, lastName, email, null, null, null);
    }

    public Member(String firstName, String lastName, String email, LocalDate dateOfBirth, String gender, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.phone = phone;
    }

    public Integer getMemberId(){return memberId;
    }
    public String getFirstName(){ return firstName;
    }

    public void setFirstName(String firstName){ this.firstName = firstName; }

    public String getLastName(){ return lastName; }
    public void setLastName(String lastName){ this.lastName = lastName; }

    public String getEmail(){
        return email;
    }

    public String setEmail(String email){
        this.email = email;
    }

    public LocalDate getDateOfBirth(){ return dateOfBirth; }

    public void setDateOfBirth(LocalDate dateOfBirth){ this.dateOfBirth = dateOfBirth;}

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public List<FitnessGoal> getGoals() { return goals;}

    public List<HealthMetric> getMetrics() { return metrics; }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString(){
        return String.format("#%d %s %s <%s> | DOB: %s | Gender: %s | Phone: %s",
                memberId, firstName, lastName, email,
                dateOfBirth == null ? "-": dateOfBirth,
                gender == null ? "-": gender,
                phone == null ? "-" : phone);
    }
}

