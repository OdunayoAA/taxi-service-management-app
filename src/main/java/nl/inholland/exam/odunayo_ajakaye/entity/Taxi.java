package nl.inholland.exam.odunayo_ajakaye.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Taxi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String licensePlate;
    private String model;
    private int passengerCapacity;

    @OneToOne(mappedBy = "taxi")
    private Driver driver;

    @OneToMany(mappedBy = "taxi", cascade = CascadeType.ALL)
    private List<Ride> rides = new ArrayList<>();
}
