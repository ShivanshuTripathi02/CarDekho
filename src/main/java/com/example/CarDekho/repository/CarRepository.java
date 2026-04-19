package com.example.CarDekho.repository;



import com.example.CarDekho.model.Car;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CarRepository {

    private List<Car> cars = new ArrayList<>();

    @PostConstruct
    public void loadCars() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = getClass().getResourceAsStream("/cars.json");
            cars = mapper.readValue(is, new TypeReference<List<Car>>() {});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Car> getAllCars() {
        return cars;
    }
}