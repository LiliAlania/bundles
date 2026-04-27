package org.example.app.item;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/touristbundle")
public class TouristBundleController {

    private final TouristBundleRepository touristBundleRepository;
    private final ProviderRepository providerRepository;

    public TouristBundleController(TouristBundleRepository touristBundleRepository,
                                   ProviderRepository providerRepository) {
        this.touristBundleRepository = touristBundleRepository;
        this.providerRepository = providerRepository;
    }

    @GetMapping
    public String listTouristBundles(Model model) {
        var touristBundles = new ArrayList<TouristBundle>();
        touristBundleRepository.findAll().forEach(touristBundles::add);
        touristBundles.sort(Comparator.comparing(TouristBundle::bundleID));

        model.addAttribute("touristBundles", touristBundles);
        model.addAttribute("priceSummary", PriceSummary.from(touristBundleRepository.pricingSummary()));

        return "touristbundle/list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        if (!model.containsAttribute("touristBundleForm")) {
            model.addAttribute("touristBundleForm", TouristBundleForm.empty());
        }

        populateFormPage(model, "Create TouristBundle", "/touristbundle/create", "Create tourist bundle");
        return "touristbundle/form";
    }

    @PostMapping("/create")
    public String createTouristBundle(@Valid @ModelAttribute("touristBundleForm") TouristBundleForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (form.providerIDValue() != null && !providerRepository.existsById(form.providerIDValue())) {
            bindingResult.rejectValue("providerID", "provider.notFound", "Selected provider does not exist.");
        }

        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Create TouristBundle", "/touristbundle/create", "Create tourist bundle");
            return "touristbundle/form";
        }

        touristBundleRepository.save(TouristBundle.of(form.bundleNameValue(), form.availableSlotsValue(), form.validityPeriodValue(), form.startDateValue(), form.endDateValue(), form.durationValue(), form.basePriceValue(), form.maxCapacityValue(), form.averageRatingValue(), form.reviewCountValue(), form.providerIDValue()));
        redirectAttributes.addFlashAttribute("successMessage", "TouristBundle created.");
        return "redirect:/touristbundle";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var touristBundle = touristBundleRepository.findById(id).orElse(null);
        if (touristBundle == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "TouristBundle not found.");
            return "redirect:/touristbundle";
        }

        if (!model.containsAttribute("touristBundleForm")) {
            model.addAttribute("touristBundleForm", TouristBundleForm.from(touristBundle));
        }

        populateFormPage(model, "Edit TouristBundle", "/touristbundle/" + id + "/edit", "Save changes");
        return "touristbundle/form";
    }

    @PostMapping("/{id}/edit")
    public String updateTouristBundle(@PathVariable Integer id,
                             @Valid @ModelAttribute("touristBundleForm") TouristBundleForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        var touristBundle = touristBundleRepository.findById(id).orElse(null);
        if (touristBundle == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "TouristBundle not found.");
            return "redirect:/touristbundle";
        }

        if (form.providerIDValue() != null && !providerRepository.existsById(form.providerIDValue())) {
            bindingResult.rejectValue("providerID", "provider.notFound", "Selected provider does not exist.");
        }

        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Edit TouristBundle", "/touristbundle/" + id + "/edit", "Save changes");
            return "touristbundle/form";
        }

        touristBundleRepository.save(touristBundle.withDetails(form.bundleNameValue(), form.availableSlotsValue(), form.validityPeriodValue(), form.startDateValue(), form.endDateValue(), form.durationValue(), form.basePriceValue(), form.maxCapacityValue(), form.averageRatingValue(), form.reviewCountValue(), form.providerIDValue()));
        redirectAttributes.addFlashAttribute("successMessage", "TouristBundle updated.");
        return "redirect:/touristbundle";
    }

    @PostMapping("/{id}/delete")
    public String deleteTouristBundle(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (!touristBundleRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "TouristBundle not found.");
            return "redirect:/touristbundle";
        }

        touristBundleRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "TouristBundle deleted.");
        return "redirect:/touristbundle";
    }

    private void populateFormPage(Model model,
                                  String pageTitle,
                                  String formAction,
                                  String submitLabel) {
        var providers = new ArrayList<Provider>();
        providerRepository.findAll().forEach(providers::add);
        providers.sort(Comparator.comparing(Provider::providerID));

        model.addAttribute("providers", providers);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("submitLabel", submitLabel);
    }

    public record TouristBundleForm(
        @NotBlank(message = "Bundle name is required.")
        @Size(max = 255, message = "Bundle name must be at most 255 characters.")
        String bundleName,
        @NotNull(message = "Available slots is required.")
        @Min(value = 0, message = "Available slots must be non-negative.")
        Integer availableSlots,
        Integer validityPeriod,
        LocalDate startDate,
        LocalDate endDate,
        Integer duration,
        @NotNull(message = "Base price is required.")
        @DecimalMin(value = "0.00", message = "Base price must be non-negative.")
        @Digits(integer = 8, fraction = 2, message = "Base price must have at most 2 decimal places.")
        BigDecimal basePrice,
        @NotNull(message = "Max capacity is required.")
        @Min(value = 1, message = "Max capacity must be at least 1.")
        Integer maxCapacity,
        @DecimalMin(value = "0.00", message = "Average rating must be non-negative.")
        @DecimalMax(value = "5.00", message = "Average rating must be at most 5.00.")
        @Digits(integer = 1, fraction = 2, message = "Average rating must have at most 2 decimal places.")
        BigDecimal averageRating,
        @NotNull(message = "Review count is required.")
        @Min(value = 0, message = "Review count must be non-negative.")
        Integer reviewCount,
        @NotNull(message = "Provider ID is required.")
        Integer providerID
    ) {
        public static TouristBundleForm empty() {
            return new TouristBundleForm("", 0, null, null, null, null, null, 1, null, 0, 1);
        }

        public static TouristBundleForm from(TouristBundle touristBundle) {
            return new TouristBundleForm(touristBundle.bundleName(), touristBundle.availableSlots(), touristBundle.validityPeriod(), touristBundle.startDate(), touristBundle.endDate(), touristBundle.duration(), touristBundle.basePrice(), touristBundle.maxCapacity(), touristBundle.averageRating(), touristBundle.reviewCount(), touristBundle.providerID());
        }

        public BigDecimal basePriceValue() {
            return basePrice.setScale(2, RoundingMode.HALF_UP);
        }

        public BigDecimal averageRatingValue() {
            return averageRating != null ? averageRating.setScale(2, RoundingMode.HALF_UP) : null;
        }

        public String bundleNameValue() {
            return bundleName.trim();
        }

        public Integer availableSlotsValue() {
            return availableSlots;
        }

        public Integer validityPeriodValue() {
            return validityPeriod;
        }

        public LocalDate startDateValue() {
            return startDate;
        }

        public LocalDate endDateValue() {
            return endDate;
        }

        public Integer durationValue() {
            return duration;
        }

        public Integer maxCapacityValue() {
            return maxCapacity;
        }

        public Integer reviewCountValue() {
            return reviewCount;
        }

        public Integer providerIDValue() {
            return providerID;
        }
    }

    public record PriceSummary(BigDecimal average, BigDecimal max, BigDecimal min) {
        public static PriceSummary from(TouristBundleRepository.PriceSummaryRow projection) {
            return new PriceSummary(
                normalize(projection.averagePrice()),
                normalize(projection.maxPrice()),
                normalize(projection.minPrice())
            );
        }

        private static BigDecimal normalize(BigDecimal value) {
            return value.setScale(2, RoundingMode.HALF_UP);
        }
    }
}
