package com.example.CarDekho.model;



import java.util.List;

public class RecommendResponse {

    private List<ScoredCar> recommendations;
    private String summary;
    private String aiSuggestion;   // populated only when Gemini AI fallback is used
    private boolean isAiFallback;  // true when no dataset results found

    public RecommendResponse(List<ScoredCar> recommendations, String summary,
                             String aiSuggestion, boolean isAiFallback) {
        this.recommendations = recommendations;
        this.summary = summary;
        this.aiSuggestion = aiSuggestion;
        this.isAiFallback = isAiFallback;
    }

    public List<ScoredCar> getRecommendations() { return recommendations; }
    public String getSummary() { return summary; }
    public String getAiSuggestion() { return aiSuggestion; }
    public boolean isAiFallback() { return isAiFallback; }

    // ── Inner class ───────────────────────────────────────────────────────────

    public static class ScoredCar {
        private Car car;
        private double score;
        private String whyRecommended;

        public ScoredCar(Car car, double score, String whyRecommended) {
            this.car = car;
            this.score = score;
            this.whyRecommended = whyRecommended;
        }

        public Car getCar() { return car; }
        public double getScore() { return score; }
        public String getWhyRecommended() { return whyRecommended; }
    }
}