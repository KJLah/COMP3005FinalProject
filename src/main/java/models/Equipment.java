package models;

import jakarta.persistence.*;
@Entity
@Table(name = "equipment")
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id")
    private int equipmentId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "operational";

    public Equipment(){}
    public Equipment(Room room, String name, String status){
        this.room = room;
        this.name = name;
        this.status = status;
    }
    public int getEquipmentId(){
        return equipmentId;
    }
    public void setRoom(Room room){
        this.room = room;
    }
    public Room getRoom(){
        return room;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getName(){
        return name;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public String getStatus(){
        return status;
    }
}
