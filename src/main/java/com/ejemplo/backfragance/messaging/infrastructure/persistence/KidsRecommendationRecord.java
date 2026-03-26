package com.ejemplo.backfragance.messaging.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "kids_recommendation_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KidsRecommendationRecord {

    @Id
    private String requestId;

    @Column(nullable = false)
    private String genero;

    private String color;
    private String superheroe;
    private String animal;

    /** JSON array con los nombres de los perfumes recomendados. Ej: ["Perfume A","Perfume B"] */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String perfumesRecommended;

    /** Estación derivada del timestamp: INVIERNO / PRIMAVERA / VERANO / OTONO */
    private String season;

    @Column(nullable = false)
    private Instant timestamp;
}
