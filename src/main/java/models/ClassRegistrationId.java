package models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key of ClassRegistration: (member_id, class_id).
 *
 * ClassRegistration is the M:N "Registers" relationship between Member and GroupClass.
 * In the relational mapping (Step 5), an M:N relationship becomes its own table whose
 * primary key is the combination of both foreign keys. This class holds that pair.
 *
 * Because the key is (member_id, class_id), the database itself stops a member from
 * registering for the same class twice: a second row with the same pair would break the primary key.
 */
@Embeddable // not a table of its own, its fields are "embedded" as columns inside the classregistration table
public class ClassRegistrationId implements Serializable { // JPA requires composite keys to be Serializable

    // First half of the key; also a foreign key to Member 
    @Column(name = "member_id")
    private int memberId;

    // Second half of the key; also a foreign key to GroupClass 
    @Column(name = "class_id")
    private int classId;

    // Empty constructor required by Hibernate, which creates the object first and then fills in the fields
    public ClassRegistrationId(){}

    public ClassRegistrationId(int memberId, int classId){
        this.memberId = memberId;
        this.classId = classId;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getClassId() {
        return classId;
    }

    /*
     * equals() and hashCode() are required for composite keys.
     * Hibernate uses them to decide whether two keys point to the same row,
     * e.g. when it looks up a registration with session.get(ClassRegistration.class, id).
     * Two keys are equal when both the member and the class match.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                              // same object
        if (!(o instanceof ClassRegistrationId)) return false;  // different type or null 
        ClassRegistrationId that = (ClassRegistrationId) o;
        return memberId == that.memberId && classId == that.classId;
    }

    // Must agree with equals(): equal keys must produce the same hash code
    @Override
    public int hashCode() {
        return Objects.hash(memberId, classId);
    }
}
