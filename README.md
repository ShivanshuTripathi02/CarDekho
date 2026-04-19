# 🚗 AI Car Recommendation System

## 🌐 Live Demo

👉 Access the application here:
**https://cardekho-h6iw.onrender.com**

⚠️ Note:
Since the backend is hosted on Render free tier, the app may take **20–40 seconds to start** if it has been inactive (cold start).

---

## 📌 What did I build and why?

I built an **AI-powered car recommendation system** that helps users quickly find the most suitable cars based on their preferences such as budget, use case, fuel type, seating, and features.

### 🎯 Problem

Users often feel overwhelmed when choosing a car due to:

* Too many options
* Lack of clarity on what fits their needs
* Difficulty comparing trade-offs

### 💡 Solution

This system:

* Filters cars based on user constraints
* Ranks them using a scoring algorithm
* Uses AI to **explain recommendations in a human-friendly way**

👉 The goal was to **reduce decision fatigue** and provide a **clear shortlist with reasoning**.

---

## ✂️ What did I deliberately cut?

To stay within the 2–3 hour scope and focus on impact:

* ❌ No authentication/login system
* ❌ No database (used static dataset instead)
* ❌ No advanced UI framework (kept it simple HTML/JS)
* ❌ No full ML model training

👉 I focused on:

* Core recommendation logic
* AI-powered explanations
* End-to-end working product

---

## ⚙️ Tech Stack (and why)

### Backend

* Java + Spring Boot

  * Fast API development
  * Clean architecture
  * Production-ready

### Frontend

* HTML + CSS

  * Lightweight
  * Quick to build
  * Minimal overhead

### AI

* Google Gemini (2.5 Flash)

  * Fast
  * Cost-efficient
  * Good for reasoning & summaries

### Deployment

* Render

---

## 🤖 What did I delegate to AI vs do manually?

### ✅ Used AI for:

* Generating **natural language explanations**
* Creating **summary of recommendations**
* Helping with prompt design

### 🧠 Did manually:

* Filtering logic
* API design
* Cost optimization (reducing AI calls)
* Error handling & fallback

---

## 🚀 Where did AI help the most?

* Turning structured data into **human-friendly insights**
* Improving **user trust with explanations**
* Speeding up development for reasoning layer

---

## ⚠️ Where did AI get in the way?

* Inconsistent formatting
* Occasional hallucination
* API quota limits (429 errors)

👉 Fixes:

* Grounded AI with dataset
* Reduced to **AI call**
* Added **fallback when AI fails**

---

## 🧠 Key Engineering Decisions

* Rule-based ranking first, AI second
* Limited results to top 3–5 cars
* Avoided duplicate recommendations
* Added graceful fallback when AI is unavailable

👉 Built a **hybrid system (deterministic + AI)**

---

## ⏱️ If I had 4 more hours, I would add:

* 💬 Chat-based recommendation UI
* ❓ “Why NOT this car” explanations
* 📊 Personalized recommendations
* ⚡ AI response caching
* 🎨 Improved UI (React + better UX)

---

## 🚀 Final Thoughts

This project focuses on:

* Simplicity
* Practical usefulness
* Smart use of AI (not overuse)

👉 The goal was to build a **fast, reliable, and explainable recommendation system**.
