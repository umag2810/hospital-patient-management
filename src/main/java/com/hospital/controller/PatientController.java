
package com.hospital.controller;

import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

@Controller
public class PatientController {

    private final PatientRepository repository;

    public PatientController(
            PatientRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/patients";
    }

    @GetMapping("/patients")
    public String listPatients(
            @RequestParam(required = false) String keyword,
            Model model,
            Authentication authentication) {

        if (keyword != null && !keyword.isBlank()) {
            model.addAttribute(
                "patients",
                repository.findByNameContainingIgnoreCase(
                    keyword.trim()
                )
            );
        } else {
            model.addAttribute(
                "patients",
                repository.findAll()
            );
        }

        boolean isAdmin =
            authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                    .equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("keyword", keyword);

        return "patients";
    }

    @GetMapping("/patients/new")
    public String newPatient(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient-form";
    }

    @PostMapping("/patients/save")
    public String savePatient(
            @Valid @ModelAttribute("patient") Patient patient,
            BindingResult result) {

        if (result.hasErrors()) {
            return "patient-form";
        }

        repository.save(patient);

        return "redirect:/patients";
    }

    @GetMapping("/patients/{id}/edit")
    public String editPatient(
            @PathVariable Long id,
            Model model) {

        Patient patient = repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Patient not found")
            );

        model.addAttribute("patient", patient);

        return "patient-form";
    }

    @PostMapping("/patients/{id}/delete")
    public String deletePatient(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/patients";
    }
}
