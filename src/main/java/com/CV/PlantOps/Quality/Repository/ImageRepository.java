package com.CV.PlantOps.Quality.Repository;

import com.CV.PlantOps.Quality.Entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
}
