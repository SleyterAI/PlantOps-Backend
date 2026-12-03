package com.CV.PlantOps.DetailDispatch;

import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
class DetailDispatchRepositoryTest {

    @Autowired
    private DetailDispatchRepository repository;

    @Test
    void findIdsDueForDelivery() {

        var status = DispatchStatus.EN_TRANSITO;
        var now = LocalDateTime.now();

        List<Long> ids = repository.findIdsDueForDelivery(
                status,
                now,
                PageRequest.of(0, 100)
        );

        System.out.println("\n========== RESULTADO ==========");
        ids.forEach(System.out::println);
        System.out.println("Total: " + ids.size());
        System.out.println("===============================\n");
    }
}

