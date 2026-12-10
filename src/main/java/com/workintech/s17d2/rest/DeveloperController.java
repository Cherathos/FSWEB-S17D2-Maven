package com.workintech.s17d2.rest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.model.JuniorDeveloper;
import com.workintech.s17d2.model.MidDeveloper;
import com.workintech.s17d2.model.SeniorDeveloper;
import com.workintech.s17d2.tax.Taxable;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/developers")
public class DeveloperController {

    public Map<Integer, Developer> developers;

    private final Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }

    // GET - Bütün developer kayıtlarını getirir.
    @GetMapping
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    // GET - ID üzerinden developer getirir.
    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable int id) {

        Developer developer = developers.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer);
    }

    // POST - Yeni developer ekler.
    @PostMapping
    public ResponseEntity<Developer> addDeveloper(@RequestBody Developer developer) {

        double salary = developer.getSalary();

        switch (developer.getExperience()) {

            case JUNIOR:
                salary -= salary * taxable.getSimpleTaxRate() / 100;
                developer = new JuniorDeveloper(
                        developer.getId(),
                        developer.getName(),
                        salary
                );
                break;

            case MID:
                salary -= salary * taxable.getMiddleTaxRate() / 100;
                developer = new MidDeveloper(
                        developer.getId(),
                        developer.getName(),
                        salary
                );
                break;

            case SENIOR:
                salary -= salary * taxable.getUpperTaxRate() / 100;
                developer = new SeniorDeveloper(
                        developer.getId(),
                        developer.getName(),
                        salary
                );
                break;
        }

        developers.put(developer.getId(), developer);

        return ResponseEntity.status(HttpStatus.CREATED).body(developer);
    }

    // PUT - Developer bilgilerini günceller.
    @PutMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(
            @PathVariable int id,
            @RequestBody Developer updatedDeveloper) {

        if (!developers.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        Developer developer;

        switch (updatedDeveloper.getExperience()) {

            case JUNIOR:
                developer = new JuniorDeveloper(
                        id,
                        updatedDeveloper.getName(),
                        updatedDeveloper.getSalary()
                );
                break;

            case MID:
                developer = new MidDeveloper(
                        id,
                        updatedDeveloper.getName(),
                        updatedDeveloper.getSalary()
                );
                break;

            case SENIOR:
                developer = new SeniorDeveloper(
                        id,
                        updatedDeveloper.getName(),
                        updatedDeveloper.getSalary()
                );
                break;

            default:
                return ResponseEntity.badRequest().build();
        }

        developers.put(id, developer);

        return ResponseEntity.ok(developer);
    }

    // DELETE - Developer kaydını siler.
    @DeleteMapping("/{id}")
    public ResponseEntity<Developer> deleteDeveloper(@PathVariable int id) {

        Developer deletedDeveloper = developers.remove(id);

        if (deletedDeveloper == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(deletedDeveloper);
    }
}