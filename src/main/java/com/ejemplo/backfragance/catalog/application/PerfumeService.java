package com.ejemplo.backfragance.catalog.application;

import com.ejemplo.backfragance.model.Perfume;
import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import java.util.List;

public class PerfumeService {
    private final PerfumeRepository perfumeRepository;

    public PerfumeService(PerfumeRepository perfumeRepository) {
        this.perfumeRepository = perfumeRepository;
    }

    public List<Perfume> getAllPerfumes() {
        return perfumeRepository.findAll();
    }

    public Perfume getPerfumeById(String id) {
        return perfumeRepository.findById(id);
    }

    public List<Perfume> getPerfumesByCategory(String category) {
        return perfumeRepository.findByCategory(category);
    }

    public List<Perfume> getPerfumesByMood(String mood) {
        return perfumeRepository.findByMood(mood);
    }
}
