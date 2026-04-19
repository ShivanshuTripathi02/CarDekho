package com.example.CarDekho.service;

import com.example.CarDekho.model.Car;
import com.example.CarDekho.model.RecommendRequest;
import com.example.CarDekho.model.RecommendResponse;
import com.example.CarDekho.model.RecommendResponse.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CarService {

    private List<Car> allCars = new ArrayList<>();
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=";

    // ── Startup: load dataset ─────────────────────────────────────────────────
    @PostConstruct
    public void loadData() {
        try (InputStream is = getClass().getResourceAsStream("/cars.json")) {
            allCars = mapper.readValue(is, new TypeReference<List<Car>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to load cars.json", e);
        }
    }

    public List<Car> getAllCars() {
        return Collections.unmodifiableList(allCars);
    }

    // ── Main recommend entry point ────────────────────────────────────────────
    public RecommendResponse recommend(RecommendRequest req) {

        // Step 1: strict filters
        List<Car> filtered = applyHardFilters(req);

        if (!filtered.isEmpty()) {
            List<ScoredCar> scored = topCars(filtered, req, 5);
            return new RecommendResponse(scored, buildSummaryAI(req, scored), null, false);
        }

        // Step 2: relax non-critical constraints and try again
        List<Car> relaxed = applyRelaxedFilters(req);
        List<ScoredCar> topRelaxed = new ArrayList<>();
        if (!relaxed.isEmpty()) {
            topRelaxed = topCars(relaxed, req, 3);
        }
        Set<Integer> selectedIds = topRelaxed.stream()
                .map(sc -> sc.getCar().getId())
                .collect(Collectors.toSet());
        List<Car> remainingCars = relaxed.stream()
                .filter(car -> !selectedIds.contains(car.getId()))
                .collect(Collectors.toList());

        List<Car> top5 = getTopCars(remainingCars, req, 5);

        // Step 3: nothing in dataset → Gemini AI suggestions
        String aiText = callGeminiForSuggestions(req, top5);
        return new RecommendResponse(
                topRelaxed,
                "No cars in our current inventory match those filters. Our AI assistant suggests:",
                aiText,
                true
        );
    }
    private List<Car> getTopCars(List<Car> cars, RecommendRequest req, int limit) {
        return cars.stream()
                .sorted(Comparator.comparingDouble(car -> computeScore((Car) car, req)).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ── Hard filters ──────────────────────────────────────────────────────────
    private List<Car> applyHardFilters(RecommendRequest req) {
        return allCars.stream()
                .filter(c -> c.getPrice_lakh() >= req.getBudgetMin())
                .filter(c -> c.getPrice_lakh() <= req.getBudgetMax())
                .filter(c -> c.getSeating_capacity() >= req.getMinSeats())
                .filter(c -> c.getSafety_rating() >= req.getMinSafetyRating())
                .filter(c -> !req.isNeedsSunroof() || c.isSunroof())
                .filter(c -> !req.isNeedsAutomatic() || c.getTransmission().equalsIgnoreCase("Automatic"))
                .filter(c -> {
                    if (req.getFuelPreference() == null || req.getFuelPreference().equalsIgnoreCase("any"))
                        return true;
                    return c.getFuel_type().equalsIgnoreCase(req.getFuelPreference());
                })
                .collect(Collectors.toList());
    }

    private List<ScoredCar> topCars(List<Car> cars, RecommendRequest req, int limit) {
        return scoreAndSort(cars, req, limit)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    private List<Car> applyRelaxedFilters(RecommendRequest req) {

        double relaxedBudget = req.getBudgetMax() * 1.3;

        return allCars.stream()
                .filter(c -> c.getPrice_lakh() <= relaxedBudget)
                .filter(c -> c.getSeating_capacity() >= req.getMinSeats())
                .filter(c -> c.getSafety_rating() >= Math.max(req.getMinSafetyRating() - 2, 0))
                .collect(Collectors.toList());
    }

    // ── Score + sort + cap at 5 ───────────────────────────────────────────────
    private List<ScoredCar> scoreAndSort(List<Car> cars, RecommendRequest req, int limit) {

        List<Car> topCars = cars.stream()
                .sorted(Comparator.comparingDouble(car -> computeScore((Car) car, req)).reversed())
                .limit(limit)
                .collect(Collectors.toList());
        return topCars.stream()
                .map(car -> new ScoredCar(
                        car,
                        computeScore(car, req),
                        buildWhyTextAI(car, req)
                ))
                .collect(Collectors.toList());
    }

    private double computeScore(Car car, RecommendRequest req) {
        double score = 0;

        // 🎯 1. Use-case match (STRONG SIGNAL)
        if (req.getUseCase() != null && car.getUse_case() != null) {
            if (car.getUse_case().contains(req.getUseCase())) {
                score += 50; // increased weight
            }
        }

        // 💰 2. Budget fit (closer to budget is GOOD, not just cheaper)
        double idealPrice = (req.getBudgetMin() + req.getBudgetMax()) / 2;
        double priceDiff = Math.abs(car.getPrice_lakh() - idealPrice);
        score += Math.max(0, 30 - priceDiff * 2);

        // ⭐ 3. User rating (trust factor)
        score += (car.getUser_rating() / 5.0) * 20;

        // 🛡️ 4. Safety (higher priority if user asked)
        double safetyWeight = req.getMinSafetyRating() >= 4 ? 25 : 15;
        score += (car.getSafety_rating() / 5.0) * safetyWeight;

        // ⛽ 5. Mileage / EV intelligence
        if ("Electric".equalsIgnoreCase(car.getFuel_type())) {
            score += 15;
        } else if (car.getMileage_kmpl() != null) {
            score += Math.min(car.getMileage_kmpl() / 25.0, 1.0) * 10;
        }

        // 🚗 6. Feature match bonus
        if (req.isNeedsSunroof() && car.isSunroof()) score += 10;
        if (req.isNeedsAutomatic() && car.getTransmission().equalsIgnoreCase("Automatic")) score += 10;

        return score;
    }
    // ── Why-recommended text ──────────────────────────────────────────────────
    private String buildWhyText(Car car, RecommendRequest req) {
        List<String> reasons = new ArrayList<>();

        if (req.getUseCase() != null && car.getUse_case() != null
                && car.getUse_case().contains(req.getUseCase())) {
            reasons.add("matches your " + req.getUseCase().replace("_", " ") + " use case");
        }
        if (car.getSafety_rating() >= 5) reasons.add("5-star safety");
        if ("Electric".equalsIgnoreCase(car.getFuel_type())) {
            reasons.add("zero fuel running cost");
        } else if (car.getMileage_kmpl() != null && car.getMileage_kmpl() >= 22) {
            reasons.add(String.format("excellent %.1f kmpl mileage", car.getMileage_kmpl()));
        }
        if (car.isSunroof() && req.isNeedsSunroof()) reasons.add("has the sunroof you wanted");
        if (car.getSeating_capacity() >= 7 && req.getMinSeats() >= 7) reasons.add("7 seats for your family");
        if (!car.getPros().isEmpty()) reasons.add(car.getPros().get(0).toLowerCase());

        if (reasons.isEmpty()) return car.getReview_summary();
        String joined = String.join(", ", reasons);
        return Character.toUpperCase(joined.charAt(0)) + joined.substring(1) + ".";
    }

    private String buildWhyTextAI(Car car, RecommendRequest req) {
        try {
            System.out.println(1);
            String prompt = String.format("""
        You are a smart car advisor.

        User:
        - Budget: %.1f lakh
        - Use case: %s
        - Fuel: %s
        - Seats: %d

        Car:
        - %s %s
        - Price: %.1f lakh
        - Mileage: %s
        - Safety: %d star
        - Highlights: %s

        Explain in 1 short sentence why this is a great match.
        Make it natural and persuasive.
        """,
                    req.getBudgetMax(),
                    req.getUseCase(),
                    req.getFuelPreference(),
                    req.getMinSeats(),
                    car.getMake(),
                    car.getModel(),
                    car.getPrice_lakh(),
                    car.getMileage_kmpl(),
                    car.getSafety_rating(),
                    car.getReview_summary()
            );

            return callGemini(prompt);

        } catch (Exception e) {
            return buildWhyText(car, req); // fallback
        }
    }
    private String buildSummary(RecommendRequest req, int count) {
        return String.format(
                "Found %d cars between ₹%.1f–%.1f lakh that fit your needs. Sorted by best match.",
                count, req.getBudgetMin(), req.getBudgetMax()
        );
    }
    private String buildSummaryAI(RecommendRequest req, List<ScoredCar> cars) {
        try{
            String names = cars.stream()
                    .map(c -> c.getCar().getMake() + " " + c.getCar().getModel())
                    .collect(Collectors.joining(", "));

            String prompt = String.format("""
                    User wants a car.
                    
                    Budget: %.1f lakh
                    Use: %s
                    
                    Suggested cars:
                    %s
                    
                    Give a short 1-line summary.
                    """, req.getBudgetMax(), req.getUseCase(), names);

            return callGemini(prompt);
        } catch (Exception e) {
            return buildSummary(req,cars.size());
        }
    }

    private String callGemini(String prompt) throws IOException, InterruptedException {
            String requestBody = mapper.writeValueAsString(Map.of(
                    "contents", List.of(Map.of(
                            "parts", List.of(Map.of("text", prompt))
                    ))
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_URL + geminiApiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode root = mapper.readTree(response.body());

            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

    }

    // ── Gemini AI fallback ────────────────────────────────────────────────────
    private String callGeminiForSuggestions(RecommendRequest req, List<Car> top5) {
        try {
            String prompt = buildGeminiPromptWithTopCars(req, top5);

            String requestBody = mapper.writeValueAsString(Map.of(
                    "contents", List.of(Map.of(
                            "parts", List.of(Map.of("text", prompt))
                    )),
                    "generationConfig", Map.of(
                            "temperature", 0.7,
                            "maxOutputTokens", 800
                    )
            ));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_URL + geminiApiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            JsonNode root = mapper.readTree(response.body());
            String text = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text").asText("");

            return text.isBlank()
                    ? "No AI suggestions available. Please try widening your budget or adjusting your filters."
                    : text;

        } catch (Exception e) {
            return "AI suggestion service is temporarily unavailable. "
                    + "Try widening your budget or relaxing your filters to see matching cars.";
        }
    }
    private String buildGeminiPromptWithTopCars(RecommendRequest req, List<Car> cars) {

        StringBuilder carList = new StringBuilder();

        for (int i = 0; i < cars.size(); i++) {
            Car c = cars.get(i);

            carList.append(String.format("""
        Car %d:
        Name: %s %s
        Price: %.1f lakh
        Fuel: %s
        Mileage: %s
        Safety: %d stars
        Seats: %d
        
        """,
                    i + 1,
                    c.getMake(),
                    c.getModel(),
                    c.getPrice_lakh(),
                    c.getFuel_type(),
                    c.getMileage_kmpl(),
                    c.getSafety_rating(),
                    c.getSeating_capacity()
            ));
        }

        return String.format("""
    You are a smart car recommendation assistant.

    IMPORTANT:
    - ONLY choose from the given cars
    - DO NOT suggest any new car

    User preferences:
    - Budget: %.1f to %.1f lakh
    - Use case: %s
    - Fuel: %s
    - Seats: %d

    Available cars:
    %s

    Task:
    - Select BEST 3 cars
    - Give 1 short reason for each
    - Give 1-line summary

    Format STRICTLY:
    Car 1: <name>
    Reason: <text>

    Car 2: <name>
    Reason: <text>

    Car 3: <name>
    Reason: <text>

    Summary: <text>
    """,
                req.getBudgetMin(),
                req.getBudgetMax(),
                req.getUseCase(),
                req.getFuelPreference(),
                req.getMinSeats(),
                carList.toString()
        );
    }

}