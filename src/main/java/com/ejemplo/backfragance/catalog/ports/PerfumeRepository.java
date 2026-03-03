package com.ejemplo.backfragance.catalog.ports;

import com.ejemplo.backfragance.model.Perfume;

import java.util.List;

public interface PerfumeRepository {
    List<Perfume> findAll();

    Perfume findById(String id);

    List<Perfume> findByCategory(String category);

    List<Perfume> findByMood(String mood);
}
