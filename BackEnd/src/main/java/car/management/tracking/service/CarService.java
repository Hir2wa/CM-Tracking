package car.management.tracking.service;

import car.management.tracking.model.Car;
import car.management.tracking.model.Fuel;
import car.management.tracking.storage.InMemoryDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarService {

    @Autowired
    private InMemoryDatabase db;

    public Car createCar(Car car) {
        db.saveCar(car);
        return car;
    }

    public List<Car> getAllCars() {
        return db.getCars();
    }

    public Car getCarById(int id) {
        return db.findCarById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
    }

    public Map<String, Object> getFuelStats(int carId) {
     
        return db.findCarById(carId)
                .map(car -> calculateStats(car.getFuels()))
                .orElse(null);
    }

    private Map<String, Object> calculateStats(List<Fuel> fuels) {
        double totalFuel = 0;
        double totalCost = 0;
        double minOdo = Double.MAX_VALUE;
        double maxOdo = Double.MIN_VALUE;

        for (Fuel f : fuels) {
            totalFuel += f.getLiters();
            totalCost += f.getPrice();
            minOdo = Math.min(minOdo, f.getOdometer());
            maxOdo = Math.max(maxOdo, f.getOdometer());
        }

        double distance = maxOdo - minOdo;
        double avgPer100km = (distance > 0) ? (totalFuel / distance) * 100 : 0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalFuel", Math.round(totalFuel * 100.0) / 100.0);
        stats.put("totalCost", Math.round(totalCost * 100.0) / 100.0);
        stats.put("avgPer100km", Math.round(avgPer100km * 100.0) / 100.0);

        return stats;
    }
}
