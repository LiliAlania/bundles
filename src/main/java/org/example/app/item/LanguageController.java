package org.example.app.item;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Comparator;

@Controller
@RequestMapping("/language")
public class LanguageController {

    private final LanguageRepository languageRepository;

    public LanguageController(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    @GetMapping
    public String listLanguages(Model model) {
        var languages = new ArrayList<Language>();
        languageRepository.findAll().forEach(languages::add);
        languages.sort(Comparator.comparing(Language::languageID));

        model.addAttribute("languages", languages);

        return "language/list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        if (!model.containsAttribute("languageForm")) {
            model.addAttribute("languageForm", LanguageForm.empty());
        }

        populateFormPage(model, "Create Language", "/language/create", "Create language");
        return "language/form";
    }

    @PostMapping("/create")
    public String createLanguage(@Valid @ModelAttribute("languageForm") LanguageForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Create Language", "/language/create", "Create language");
            return "language/form";
        }

        languageRepository.save(Language.of(form.languageNameValue()));
        redirectAttributes.addFlashAttribute("successMessage", "Language created.");
        return "redirect:/language";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var language = languageRepository.findById(id).orElse(null);
        if (language == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Language not found.");
            return "redirect:/language";
        }

        if (!model.containsAttribute("languageForm")) {
            model.addAttribute("languageForm", LanguageForm.from(language));
        }

        populateFormPage(model, "Edit Language", "/language/" + id + "/edit", "Save changes");
        return "language/form";
    }

    @PostMapping("/{id}/edit")
    public String updateLanguage(@PathVariable Integer id,
                             @Valid @ModelAttribute("languageForm") LanguageForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        var language = languageRepository.findById(id).orElse(null);
        if (language == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Language not found.");
            return "redirect:/language";
        }

        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Edit Language", "/language/" + id + "/edit", "Save changes");
            return "language/form";
        }

        languageRepository.save(language.withDetails(form.languageNameValue()));
        redirectAttributes.addFlashAttribute("successMessage", "Language updated.");
        return "redirect:/language";
    }

    @PostMapping("/{id}/delete")
    public String deleteLanguage(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (!languageRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Language not found.");
            return "redirect:/language";
        }

        languageRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Language deleted.");
        return "redirect:/language";
    }

    private void populateFormPage(Model model,
                                  String pageTitle,
                                  String formAction,
                                  String submitLabel) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("submitLabel", submitLabel);
    }

    public record LanguageForm(
        @NotBlank(message = "Language name is required.")
        @Size(max = 100, message = "Language name must be at most 100 characters.")
        String languageName
    ) {
        public static LanguageForm empty() {
            return new LanguageForm("");
        }

        public static LanguageForm from(Language language) {
            return new LanguageForm(language.languageName());
        }

        public String languageNameValue() {
            return languageName.trim();
        }
    }
}