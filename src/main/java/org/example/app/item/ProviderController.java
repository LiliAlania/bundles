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
@RequestMapping("/provider")
public class ProviderController {

    private final ProviderRepository providerRepository;

    public ProviderController(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @GetMapping
    public String listProviders(Model model) {
        var providers = new ArrayList<Provider>();
        providerRepository.findAll().forEach(providers::add);
        providers.sort(Comparator.comparing(Provider::providerID));

        model.addAttribute("providers", providers);

        return "provider/list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        if (!model.containsAttribute("providerForm")) {
            model.addAttribute("providerForm", ProviderForm.empty());
        }

        populateFormPage(model, "Create Provider", "/provider/create", "Create provider");
        return "provider/form";
    }

    @PostMapping("/create")
    public String createProvider(@Valid @ModelAttribute("providerForm") ProviderForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Create Provider", "/provider/create", "Create provider");
            return "provider/form";
        }

        providerRepository.save(Provider.of(form.providerNameValue(), form.parentProviderIDValue()));
        redirectAttributes.addFlashAttribute("successMessage", "Provider created.");
        return "redirect:/provider";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var provider = providerRepository.findById(id).orElse(null);
        if (provider == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Provider not found.");
            return "redirect:/provider";
        }

        if (!model.containsAttribute("providerForm")) {
            model.addAttribute("providerForm", ProviderForm.from(provider));
        }

        populateFormPage(model, "Edit Provider", "/provider/" + id + "/edit", "Save changes");
        return "provider/form";
    }

    @PostMapping("/{id}/edit")
    public String updateProvider(@PathVariable Integer id,
                             @Valid @ModelAttribute("providerForm") ProviderForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        var provider = providerRepository.findById(id).orElse(null);
        if (provider == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Provider not found.");
            return "redirect:/provider";
        }

        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Edit Provider", "/provider/" + id + "/edit", "Save changes");
            return "provider/form";
        }

        providerRepository.save(provider.withDetails(form.providerNameValue(), form.parentProviderIDValue()));
        redirectAttributes.addFlashAttribute("successMessage", "Provider updated.");
        return "redirect:/provider";
    }

    @PostMapping("/{id}/delete")
    public String deleteProvider(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (!providerRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Provider not found.");
            return "redirect:/provider";
        }

        providerRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Provider deleted.");
        return "redirect:/provider";
    }

    private void populateFormPage(Model model,
                                  String pageTitle,
                                  String formAction,
                                  String submitLabel) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("submitLabel", submitLabel);
    }

    public record ProviderForm(
        @NotBlank(message = "Provider name is required.")
        @Size(max = 255, message = "Provider name must be at most 255 characters.")
        String providerName,
        Integer parentProviderID
    ) {
        public static ProviderForm empty() {
            return new ProviderForm("", null);
        }

        public static ProviderForm from(Provider provider) {
            return new ProviderForm(provider.providerName(), provider.parentProviderID());
        }

        public String providerNameValue() {
            return providerName.trim();
        }

        public Integer parentProviderIDValue() {
            return parentProviderID;
        }
    }
}