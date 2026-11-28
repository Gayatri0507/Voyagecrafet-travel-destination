package com.voyagecraft.packageservice;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackageControllerTest {

    @Mock
    private TravelPackageRepository repo;

    @InjectMocks
    private PackageController controller;

    @Test
    void getPackage_shouldReturnPackage() {

        TravelPackage p =
        	    new TravelPackage("Goa", 5000, 10);

        	p.setPackageId(1L);

        when(repo.findById(1L))
                .thenReturn(Optional.of(p));

        var response = controller.get(1L);

        assertThat(response.getStatusCode().value())
                .isEqualTo(200);

        assertThat(response.getBody().getDestination())
                .isEqualTo("Goa");
    }

    @Test
    void getPackage_whenNotFound_shouldReturn404() {

        when(repo.findById(99L))
                .thenReturn(Optional.empty());

        var response = controller.get(99L);

        assertThat(response.getStatusCode().value())
                .isEqualTo(404);
    }
}