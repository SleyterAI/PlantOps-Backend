package com.CV.PlantOps.Quality;

import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Repository.QualityInspectionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class ExistsByDispatchTest {

    @Autowired
    private QualityInspectionRepository repository;

    @Test
    void findAllWithoutDispatch() {

        List<QualityInspection> inspections =
                repository.findAllWithoutDispatch();

        inspections.forEach(inspection -> {
            System.out.println(
                    "ID: " + inspection.getId()
                            + " | Lote: " + inspection.getBatch().getId()
                            + " | Resultado: " + inspection.getResult()
                            + " | Resultado: " + inspection.getInspectionDate()

            );
        });

        assertNotNull(inspections);
    }
}
