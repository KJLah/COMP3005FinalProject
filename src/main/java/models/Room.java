package models;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "room")
// CHECK constraint in the table: a room must hold at least one person
@Check(constraints = "capacity > 0")

public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private int roomId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    public Room(){}
    public Room(String name, int capacity){
        this.name = name;
        this.capacity = capacity;
    }

    public  int getRoomId(){
        return roomId;
    }

    public void setName(String name){
        this.name = name;
    }
    public String getName(){
        return name;
    }
    public void setCapacity(int capacity){
        this.capacity = capacity;
    }
    public int getCapacity(){
        return capacity;
    }
}
