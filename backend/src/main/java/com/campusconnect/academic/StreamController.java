package com.campusconnect.academic;

import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/streams")
public class StreamController {

    @GetMapping
    @Cacheable("publicStreams")
    public List<StreamDto> getPublicStreams() {
        // Demo data only. Replace with a PostgreSQL-backed service/repository.
        return List.of(
            new StreamDto("MPC", "Mathematics, Physics, Chemistry"),
            new StreamDto("BIPC", "Biology, Physics, Chemistry")
        );
    }

    @PostMapping("/cache/evict")
    @CacheEvict(value = "publicStreams", allEntries = true)
    public void evictCache() {
        // Temporary development endpoint. Remove or secure before production.
    }
}
