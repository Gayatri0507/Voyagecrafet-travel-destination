package com.voyagecraft.packageservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final TravelPackageRepository repo;

    public PackageController(TravelPackageRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<TravelPackage> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TravelPackage> get(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public TravelPackage create(@RequestBody TravelPackage p) {
        return repo.save(p);
    }

    @PutMapping("/{id}/reserve")
    public ResponseEntity<?> reserve(@PathVariable Long id) {

        return repo.findById(id).map(packageData -> {

            if (packageData.getAvailability() <= 0) {
                return ResponseEntity.badRequest()
                        .body("Package is sold out");
            }

            packageData.setAvailability(
                    packageData.getAvailability() - 1
            );

            TravelPackage saved = repo.save(packageData);

            return ResponseEntity.ok(saved);

        }).orElseGet(() ->
                ResponseEntity.notFound().build()
        );
    }

    @PutMapping("/{id}/release")
    public ResponseEntity<?> release(@PathVariable Long id) {

        return repo.findById(id).map(packageData -> {

            packageData.setAvailability(
                    packageData.getAvailability() + 1
            );

            TravelPackage saved = repo.save(packageData);

            return ResponseEntity.ok(saved);

        }).orElseGet(() ->
                ResponseEntity.notFound().build()
        );
    }
}