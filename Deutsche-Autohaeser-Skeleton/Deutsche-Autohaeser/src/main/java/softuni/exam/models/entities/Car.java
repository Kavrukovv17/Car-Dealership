package softuni.exam.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import softuni.exam.models.entities.enums.CarType;

@Entity
@Table(name = "cars", uniqueConstraints = @UniqueConstraint(columnNames = "vin"))
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Pattern(regexp = "^[A-Za-z0-9]{17}$")
    @Column(nullable = false, unique = true)
    private String vin;


    @Column(nullable = false)
    private int mileage;

    @Enumerated(EnumType.STRING)
    @Column(name = "car_type", nullable = false)
    private CarType carType;

    @ManyToOne
    @JoinColumn(name = "dealership_id", nullable = true)
    private Dealership dealership;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public CarType getCarType() {
        return carType;
    }

    public void setCarType(CarType carType) {
        this.carType = carType;
    }

    public Dealership getDealership() {
        return dealership;
    }

    public void setDealership(Dealership dealership) {
        this.dealership = dealership;
    }
}

