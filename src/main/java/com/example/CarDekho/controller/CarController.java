package com.example.CarDekho.controller;



import com.example.CarDekho.model.Car;
import com.example.CarDekho.model.RecommendRequest;
import com.example.CarDekho.model.RecommendResponse;
import com.example.CarDekho.service.CarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")   // allow the plain-HTML frontend on any port
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    /** Return the full catalogue — used by Browse page */
    @GetMapping("/cars")
    public List<Car> getAllCars() {
        return carService.getAllCars();
    }

    /** Smart recommendation endpoint */
    @PostMapping("/recommend")
    public ResponseEntity<RecommendResponse> recommend(@RequestBody RecommendRequest request) {
        RecommendResponse response = carService.recommend(request);
        return ResponseEntity.ok(response);
    }

    /** Health check */
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
