package car.management.tracking.controller;

import car.management.tracking.model.Fuel;
import car.management.tracking.service.FuelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cars")
public class FuelController {

    @Autowired
    private FuelService fuelService;

    @PostMapping("/{id}/fuel")
    public ResponseEntity<Fuel> addFuel(@PathVariable int id, @RequestBody Fuel fuel) {
        Fuel added = fuelService.addFuel(id, fuel);
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @GetMapping("/{id}/fuel")
    public ResponseEntity<List<Fuel>> getFuelHistory(@PathVariable int id) {
        return ResponseEntity.ok(fuelService.getFuelHistory(id));
    }

    @GetMapping("/{id}/fuel/stats")
    public ResponseEntity<Map<String, Object>> getFuelStats(@PathVariable int id) {
        return ResponseEntity.ok(fuelService.getFuelStats(id));
    }
}
