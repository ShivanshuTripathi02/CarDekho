package com.example.CarDekho.model;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Car {

    private int id;
    private String make;
    private String model;
    private String variant;
    private int year;
    private double price_lakh;
    private String body_type;
    private String fuel_type;
    private String transmission;
    private int seating_capacity;
    private Double mileage_kmpl;
    private Integer range_km;
    private Integer engine_cc;
    private double power_bhp;
    private int boot_space_litres;
    private int safety_rating;
    private boolean abs;
    private int airbags;
    private boolean sunroof;
    private boolean cruise_control;
    private boolean touchscreen;
    private List<String> use_case;
    private List<String> pros;
    private List<String> cons;
    private double user_rating;
    private String review_summary;

    // ── Getters ──────────────────────────────────────────────────────────────

    public int getId() { return id; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getVariant() { return variant; }
    public int getYear() { return year; }
    public double getPrice_lakh() { return price_lakh; }
    public String getBody_type() { return body_type; }
    public String getFuel_type() { return fuel_type; }
    public String getTransmission() { return transmission; }
    public int getSeating_capacity() { return seating_capacity; }
    public Double getMileage_kmpl() { return mileage_kmpl; }
    public Integer getRange_km() { return range_km; }
    public Integer getEngine_cc() { return engine_cc; }
    public double getPower_bhp() { return power_bhp; }
    public int getBoot_space_litres() { return boot_space_litres; }
    public int getSafety_rating() { return safety_rating; }
    public boolean isAbs() { return abs; }
    public int getAirbags() { return airbags; }
    public boolean isSunroof() { return sunroof; }
    public boolean isCruise_control() { return cruise_control; }
    public boolean isTouchscreen() { return touchscreen; }
    public List<String> getUse_case() { return use_case; }
    public List<String> getPros() { return pros; }
    public List<String> getCons() { return cons; }
    public double getUser_rating() { return user_rating; }
    public String getReview_summary() { return review_summary; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setId(int id) { this.id = id; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setVariant(String variant) { this.variant = variant; }
    public void setYear(int year) { this.year = year; }
    public void setPrice_lakh(double price_lakh) { this.price_lakh = price_lakh; }
    public void setBody_type(String body_type) { this.body_type = body_type; }
    public void setFuel_type(String fuel_type) { this.fuel_type = fuel_type; }
    public void setTransmission(String transmission) { this.transmission = transmission; }
    public void setSeating_capacity(int seating_capacity) { this.seating_capacity = seating_capacity; }
    public void setMileage_kmpl(Double mileage_kmpl) { this.mileage_kmpl = mileage_kmpl; }
    public void setRange_km(Integer range_km) { this.range_km = range_km; }
    public void setEngine_cc(Integer engine_cc) { this.engine_cc = engine_cc; }
    public void setPower_bhp(double power_bhp) { this.power_bhp = power_bhp; }
    public void setBoot_space_litres(int boot_space_litres) { this.boot_space_litres = boot_space_litres; }
    public void setSafety_rating(int safety_rating) { this.safety_rating = safety_rating; }
    public void setAbs(boolean abs) { this.abs = abs; }
    public void setAirbags(int airbags) { this.airbags = airbags; }
    public void setSunroof(boolean sunroof) { this.sunroof = sunroof; }
    public void setCruise_control(boolean cruise_control) { this.cruise_control = cruise_control; }
    public void setTouchscreen(boolean touchscreen) { this.touchscreen = touchscreen; }
    public void setUse_case(List<String> use_case) { this.use_case = use_case; }
    public void setPros(List<String> pros) { this.pros = pros; }
    public void setCons(List<String> cons) { this.cons = cons; }
    public void setUser_rating(double user_rating) { this.user_rating = user_rating; }
    public void setReview_summary(String review_summary) { this.review_summary = review_summary; }
}



//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//import lombok.Data;
//import java.util.List;
//
//@Data
//@JsonIgnoreProperties(ignoreUnknown = true)
//public class Car {
//
//    private int id;
//    private String make;
//    private String model;
//    private String variant;
//    private int year;
//
//    private double price_lakh;
//    private String body_type;
//    private String fuel_type;
//    private String transmission;
//
//    private int seating_capacity;
//    private Double mileage_kmpl;   // nullable
//    private Integer range_km;      // for EV
//
//    private int safety_rating;
//    private double user_rating;
//
//    private List<String> use_case;
//
//    private List<String> pros;
//    private List<String> cons;
//
//    private String review_summary;
//}