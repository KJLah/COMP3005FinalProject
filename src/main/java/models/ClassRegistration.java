package models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * The M:N "Registers" relationship between Member and GroupClass.
 * A member can register for many classes, and a class has many members.
 *
 * Mapped as its own entity (not @ManyToMany) because the relationship has an attribute, registered_at.
 * @ManyToMany can only create a plain join table with the two foreign keys, so there would be nowhere to store it.
 *
 * The composite primary key (member_id, class_id) stops a member registering for the same class twice.
 */
@Entity // Hibernate creates a table for this class
@Table(name = "classregistration")
public class ClassRegistration {

    // The primary key is the (member_id, class_id) pair defined in ClassRegistrationId
    @EmbeddedId
    private ClassRegistrationId id = new ClassRegistrationId();

    // Each registration belongs to exactly one member.
    // @MapsId("memberId"): the member_id column is both this foreign key AND half of the primary key,
    // so Hibernate goes and fills id.memberId from this Member instead of storing the column twice.
    // LAZY: the Member is only loaded from the database when getMember() is actually used.
    @MapsId("memberId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false) // FK -> member(member_id)
    private Member member;

    // Each registration is for exactly one group class 
    @MapsId("classId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false) // FK -> groupclass(class_id)
    private GroupClass groupClass;

    // The relationship's own attribute: when the member registered. Defaults to "now".
    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    // Empty constructor required by Hibernate
    public ClassRegistration(){}

    // Used when a member registers: builds the composite key from the two objects
    public ClassRegistration(Member member, GroupClass groupClass){
        this.member = member;
        this.groupClass = groupClass;
        this.id = new ClassRegistrationId(member.getMemberId(), groupClass.getClassId());
    }

    public ClassRegistrationId getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public GroupClass getGroupClass() {
        return groupClass;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
