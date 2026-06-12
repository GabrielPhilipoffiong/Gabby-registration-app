package com.devops.registration.controller;

import com.devops.registration.entity.Applicant;
import com.devops.registration.repository.ApplicantRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Handles the registration form UI and submission.
 * Mapped to "/" so the app works correctly at http://localhost:8080/
 */
@Controller
public class RegistrationController {

    private final ApplicantRepository applicantRepository;

    public RegistrationController(ApplicantRepository applicantRepository) {
        this.applicantRepository = applicantRepository;
    }

    /**
     * Display the registration form + list of all applicants.
     */
    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("applicant", new Applicant());
        model.addAttribute("applicants", applicantRepository.findAll());
        return "register";   // → templates/register.html
    }

    /**
     * Handle form submission.
     * Validates input, checks for duplicate email, saves to DB.
     */
    @PostMapping("/register")
    public String registerApplicant(
            @Valid Applicant applicant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Return to form if validation errors exist
        if (bindingResult.hasErrors()) {
            model.addAttribute("applicants", applicantRepository.findAll());
            return "register";
        }

        // Duplicate email check
        if (applicantRepository.existsByEmail(applicant.getEmail())) {
            bindingResult.rejectValue("email", "duplicate",
                    "This email is already registered.");
            model.addAttribute("applicants", applicantRepository.findAll());
            return "register";
        }

        applicantRepository.save(applicant);
        redirectAttributes.addFlashAttribute("successMessage",
                "✅ " + applicant.getName() + " registered successfully!");

        return "redirect:/";
    }

    /**
     * View all registered applicants (standalone page).
     */
    @GetMapping("/applicants")
    public String listApplicants(Model model) {
        List<Applicant> all = applicantRepository.findAll();
        model.addAttribute("applicants", all);
        return "applicants";  // → templates/applicants.html
    }
}
