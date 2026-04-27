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
@RequestMapping("/booking")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final TouristBundleRepository touristBundleRepository;

    public BookingController(BookingRepository bookingRepository, CustomerRepository customerRepository, TouristBundleRepository touristBundleRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.touristBundleRepository = touristBundleRepository;
    }

    @GetMapping
    public String listBookings(Model model) {
        var bookings = new ArrayList<Booking>();
        bookingRepository.findAll().forEach(bookings::add);
        bookings.sort(Comparator.comparing(Booking::bookingID));

        model.addAttribute("bookings", bookings);
        return "booking/list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        if (!model.containsAttribute("bookingForm")) {
            model.addAttribute("bookingForm", BookingForm.empty());
        }

        populateFormPage(model, "Create Booking", "/booking/create", "Create booking");
        return "booking/form";
    }

    @PostMapping("/create")
    public String createBooking(@Valid @ModelAttribute("bookingForm") BookingForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Create Booking", "/booking/create", "Create booking");
            return "booking/form";
        }

        // Validate customer ID is in valid range (1-10)
        if (form.customerID() < 1 || form.customerID() > 10) {
            bindingResult.rejectValue("customerID", "error.bookingForm", "Customer ID must be between 1 and 10.");
            populateFormPage(model, "Create Booking", "/booking/create", "Create booking");
            return "booking/form";
        }

        // Validate bundle exists and has available slots
        var bundle = touristBundleRepository.findById(form.bundleID()).orElse(null);
        if (bundle == null) {
            bindingResult.rejectValue("bundleID", "error.bookingForm", "Bundle does not exist.");
            populateFormPage(model, "Create Booking", "/booking/create", "Create booking");
            return "booking/form";
        }
        if (bundle.availableSlots() <= 0) {
            bindingResult.rejectValue("bundleID", "error.bookingForm", "No available slots for this bundle.");
            populateFormPage(model, "Create Booking", "/booking/create", "Create booking");
            return "booking/form";
        }

        // Create booking
        var booking = Booking.of(form.bookingDateValue(), form.totalPriceValue(), form.customerID(), form.bundleID());
        bookingRepository.save(booking);

        // Decrement available slots
        var updatedBundle = bundle.withDetails(bundle.bundleName(), bundle.availableSlots() - 1, bundle.validityPeriod(),
            bundle.startDate(), bundle.endDate(), bundle.duration(), bundle.basePrice(), bundle.maxCapacity(),
            bundle.averageRating(), bundle.reviewCount(), bundle.providerID());
        touristBundleRepository.save(updatedBundle);

        redirectAttributes.addFlashAttribute("successMessage", "Booking created.");
        return "redirect:/booking";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found.");
            return "redirect:/booking";
        }

        if (!model.containsAttribute("bookingForm")) {
            model.addAttribute("bookingForm", BookingForm.from(booking));
        }

        populateFormPage(model, "Edit Booking", "/booking/" + id + "/edit", "Save changes");
        return "booking/form";
    }

    @PostMapping("/{id}/edit")
    public String updateBooking(@PathVariable Integer id,
                               @Valid @ModelAttribute("bookingForm") BookingForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        var booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found.");
            return "redirect:/booking";
        }

        if (bindingResult.hasErrors()) {
            populateFormPage(model, "Edit Booking", "/booking/" + id + "/edit", "Save changes");
            return "booking/form";
        }

        // Update booking (only date and price can be changed)
        var updatedBooking = booking.withDetails(form.bookingDateValue(), form.totalPriceValue(), booking.customerID(), booking.bundleID());
        bookingRepository.save(updatedBooking);

        redirectAttributes.addFlashAttribute("successMessage", "Booking updated.");
        return "redirect:/booking";
    }

    @PostMapping("/{id}/delete")
    public String deleteBooking(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        var booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found.");
            return "redirect:/booking";
        }

        // Get bundle to increment slots
        var bundle = touristBundleRepository.findById(booking.bundleID()).orElse(null);
        if (bundle != null) {
            var updatedBundle = bundle.withDetails(bundle.bundleName(), bundle.availableSlots() + 1, bundle.validityPeriod(),
                bundle.startDate(), bundle.endDate(), bundle.duration(), bundle.basePrice(), bundle.maxCapacity(),
                bundle.averageRating(), bundle.reviewCount(), bundle.providerID());
            touristBundleRepository.save(updatedBundle);
        }

        bookingRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Booking deleted.");
        return "redirect:/booking";
    }

    private void populateFormPage(Model model,
                                  String pageTitle,
                                  String formAction,
                                  String submitLabel) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("submitLabel", submitLabel);

        // Populate available bundles
        var availableBundles = touristBundleRepository.findAvailableBundles();
        availableBundles.sort(Comparator.comparing(TouristBundle::bundleID));
        model.addAttribute("availableBundles", availableBundles);
    }

    public record BookingForm(
        @NotNull(message = "Customer ID is required.")
        Integer customerID,
        @NotNull(message = "Bundle ID is required.")
        Integer bundleID,
        @NotNull(message = "Booking date is required.")
        LocalDate bookingDate,
        @NotNull(message = "Total price is required.")
        @DecimalMin(value = "0.01", message = "Total price must be greater than 0.")
        @Digits(integer = 8, fraction = 2, message = "Total price must have at most 2 decimal places.")
        BigDecimal totalPrice
    ) {
        public static BookingForm empty() {
            return new BookingForm(null, null, LocalDate.now(), BigDecimal.ZERO);
        }

        public static BookingForm from(Booking booking) {
            return new BookingForm(booking.customerID(), booking.bundleID(), booking.bookingDate(), booking.totalPrice());
        }

        public LocalDate bookingDateValue() {
            return bookingDate;
        }

        public BigDecimal totalPriceValue() {
            return totalPrice.setScale(2, RoundingMode.HALF_UP);
        }
    }
}