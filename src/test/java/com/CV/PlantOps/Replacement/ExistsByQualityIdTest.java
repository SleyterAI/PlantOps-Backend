package com.CV.PlantOps.Replacement;

import com.CV.PlantOps.Replacements.Repository.ReplacementClaimRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
public class ExistsByQualityIdTest {

    @Autowired
    private ReplacementClaimRepository repository;

    @Test
    void verifiedIfExists() {

        // Arrange
        Long qualityInspectionId = 3L;

        // Act
        boolean result = repository.existsByQualityInspectionId(qualityInspectionId);

        // Assert
        assertThat(result).isTrue();
    }
}
