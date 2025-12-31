package car.management.tracking.storage;

import car.management.tracking.model.Car;
import car.management.tracking.model.Fuel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class InMemoryDatabase {

    private final List<Car> cars = new ArrayList<>();
    private int nextCarId = 1;

    public List<Car> getCars() {
        return cars;
    }

    public void saveCar(Car car) {
        car.setId(nextCarId++);
        cars.add(car);
    }

    // Using Optional for null-safe car lookup
    public Optional<Car> findCarById(int id) {
        return cars.stream()
                .filter(car -> car.getId() == id)
                .findFirst();
    }

    public List<Car> findAllCars() {
        return cars;
    }

    public void saveFuel(int carId, Fuel fuel) {
        findCarById(carId).ifPresent(car -> car.addFuel(fuel));
    }
}
