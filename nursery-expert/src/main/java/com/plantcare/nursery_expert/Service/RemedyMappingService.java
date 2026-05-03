package com.plantcare.nursery_expert.Service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps ML model disease class names → remedy text.
 *
 * Disease names match the PlantVillage dataset labels used by the model.
 * Format: "PlantName___DiseaseName" (triple underscore).
 *
 * Design: hardcoded Map loaded once at startup via @PostConstruct.
 * Falls back to a generic message if disease not in map.
 */
@Service
public class RemedyMappingService {

    private static final Logger log = LoggerFactory.getLogger(RemedyMappingService.class);

    private final Map<String, String> remedyMap = new HashMap<>();

    @PostConstruct
    public void init() {
        // Apple
        remedyMap.put("Apple___Apple_scab",
            "Apply fungicide (Captan or Mancozeb) at bud break and every 7-10 days. " +
            "Remove and destroy infected leaves. Improve air circulation by pruning.");
        remedyMap.put("Apple___Black_rot",
            "Prune out dead wood and mummified fruit. Apply copper-based fungicide. " +
            "Remove infected fruit from the tree immediately.");
        remedyMap.put("Apple___Cedar_apple_rust",
            "Apply myclobutanil or propiconazole fungicide from tight cluster through " +
            "cover sprays. Remove nearby cedar/juniper hosts if possible.");
        remedyMap.put("Apple___healthy", "No treatment needed. Plant appears healthy.");

        // Blueberry
        remedyMap.put("Blueberry___healthy", "No treatment needed. Plant appears healthy.");

        // Cherry
        remedyMap.put("Cherry_(including_sour)___Powdery_mildew",
            "Apply sulfur-based or potassium bicarbonate fungicide. " +
            "Improve air circulation. Avoid overhead irrigation.");
        remedyMap.put("Cherry_(including_sour)___healthy", "No treatment needed. Plant appears healthy.");

        // Corn/Maize
        remedyMap.put("Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot",
            "Apply triazole fungicides (tebuconazole or propiconazole). " +
            "Use resistant hybrids and rotate crops. Till under crop debris.");
        remedyMap.put("Corn_(maize)___Common_rust_",
            "Apply fungicide (propiconazole) if rust is severe. " +
            "Plant rust-resistant hybrids. Scout early.");
        remedyMap.put("Corn_(maize)___Northern_Leaf_Blight",
            "Apply fungicide at VT/R1 stage. Use resistant varieties. " +
            "Rotate crops and till infected debris.");
        remedyMap.put("Corn_(maize)___healthy", "No treatment needed. Plant appears healthy.");

        // Grape
        remedyMap.put("Grape___Black_rot",
            "Apply mancozeb, myclobutanil, or captan fungicide from bud break. " +
            "Remove mummified berries and infected leaves. Improve airflow.");
        remedyMap.put("Grape___Esca_(Black_Measles)",
            "No curative treatment. Remove infected wood. Apply thiophanate-methyl " +
            "to pruning wounds. Keep vines healthy to slow progression.");
        remedyMap.put("Grape___Leaf_blight_(Isariopsis_Leaf_Spot)",
            "Apply copper-based or mancozeb fungicide. Remove infected leaves. " +
            "Avoid overhead watering.");
        remedyMap.put("Grape___healthy", "No treatment needed. Plant appears healthy.");

        // Orange
        remedyMap.put("Orange___Haunglongbing_(Citrus_greening)",
            "No cure. Remove infected trees immediately to prevent spread. " +
            "Control the Asian citrus psyllid vector with imidacloprid or pyrethroid. " +
            "Use certified disease-free planting material.");

        // Peach
        remedyMap.put("Peach___Bacterial_spot",
            "Apply copper bactericide during dormancy and through the season. " +
            "Use resistant cultivars. Avoid overhead irrigation.");
        remedyMap.put("Peach___healthy", "No treatment needed. Plant appears healthy.");

        // Pepper
        remedyMap.put("Pepper,_bell___Bacterial_spot",
            "Apply copper-based bactericide preventatively. " +
            "Use disease-free seed. Rotate crops. Avoid working in wet foliage.");
        remedyMap.put("Pepper,_bell___healthy", "No treatment needed. Plant appears healthy.");

        // Potato
        remedyMap.put("Potato___Early_blight",
            "Apply chlorothalonil, mancozeb, or azoxystrobin fungicide. " +
            "Remove infected foliage. Ensure adequate plant nutrition.");
        remedyMap.put("Potato___Late_blight",
            "Apply mancozeb or chlorothalonil preventatively. " +
            "Remove and destroy infected plants immediately — late blight spreads very fast. " +
            "Use certified seed potatoes.");
        remedyMap.put("Potato___healthy", "No treatment needed. Plant appears healthy.");

        // Raspberry
        remedyMap.put("Raspberry___healthy", "No treatment needed. Plant appears healthy.");

        // Soybean
        remedyMap.put("Soybean___healthy", "No treatment needed. Plant appears healthy.");

        // Squash
        remedyMap.put("Squash___Powdery_mildew",
            "Apply potassium bicarbonate, neem oil, or sulfur fungicide. " +
            "Improve air circulation. Water at the base of plants.");

        // Strawberry
        remedyMap.put("Strawberry___Leaf_scorch",
            "Remove and destroy infected leaves. Apply copper fungicide. " +
            "Avoid overhead irrigation. Use resistant varieties.");
        remedyMap.put("Strawberry___healthy", "No treatment needed. Plant appears healthy.");

        // Tomato
        remedyMap.put("Tomato___Bacterial_spot",
            "Apply copper bactericide + mancozeb. Use disease-free transplants. " +
            "Avoid overhead irrigation. Rotate crops annually.");
        remedyMap.put("Tomato___Early_blight",
            "Apply chlorothalonil or mancozeb every 7-10 days. " +
            "Mulch soil to prevent spore splash. Remove lower infected leaves.");
        remedyMap.put("Tomato___Late_blight",
            "Apply mancozeb or chlorothalonil immediately. Remove infected plants. " +
            "Ensure good drainage and airflow. Use resistant varieties.");
        remedyMap.put("Tomato___Leaf_Mold",
            "Apply fungicide (chlorothalonil or copper). Reduce humidity. " +
            "Increase airflow inside greenhouse.");
        remedyMap.put("Tomato___Septoria_leaf_spot",
            "Apply chlorothalonil, mancozeb, or copper fungicide. " +
            "Remove infected leaves. Avoid wetting foliage.");
        remedyMap.put("Tomato___Spider_mites Two-spotted_spider_mite",
            "Apply miticide (abamectin or spiromesifen). " +
            "Spray undersides of leaves. Increase humidity — mites thrive in dry conditions.");
        remedyMap.put("Tomato___Target_Spot",
            "Apply fungicide with azoxystrobin or difenoconazole. " +
            "Remove infected leaves. Avoid dense planting.");
        remedyMap.put("Tomato___Tomato_Yellow_Leaf_Curl_Virus",
            "No cure. Remove and destroy infected plants. " +
            "Control the whitefly vector with imidacloprid. Use virus-resistant varieties.");
        remedyMap.put("Tomato___Tomato_mosaic_virus",
            "No cure. Remove infected plants. Disinfect tools with 10% bleach. " +
            "Control aphid vectors. Use resistant varieties.");
        remedyMap.put("Tomato___healthy", "No treatment needed. Plant appears healthy.");

        log.info("RemedyMappingService initialized with {} disease entries", remedyMap.size());
    }

    /**
     * Returns the remedy for the given ML disease class name.
     * Falls back to a generic message if no specific remedy is mapped.
     */
    public String getRemedy(String diseaseName) {
        return remedyMap.getOrDefault(diseaseName,
            "Consult a plant pathologist. General recommendation: isolate affected plant, " +
            "improve drainage and air circulation, and avoid over-watering. " +
            "Disease: " + diseaseName);
    }

    public Map<String, String> getAllRemedies() {
        return Map.copyOf(remedyMap);
    }
}
