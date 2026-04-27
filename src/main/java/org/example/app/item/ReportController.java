package org.example.app.item;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final JdbcTemplate jdbcTemplate;
    private final List<ReportLink> reports = List.of(
        new ReportLink("bundle-listing", "Bundle Listing", "vw_BundleListing"),
        new ReportLink("bundle-popularity", "Bundle Popularity", "vw_BundlePopularity"),
        new ReportLink("bundle-discounts", "Bundle Discounts", "vw_BundleDiscounts"),
        new ReportLink("booking-confirmation", "Booking Confirmation", "vw_BookingConfirmation")
    );

    public ReportController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("reports", reports);
        return "reports/index";
    }

    @GetMapping("/{reportId}")
    public String viewReport(@PathVariable String reportId, Model model) {
        var report = reports.stream()
            .filter(r -> r.id().equals(reportId))
            .findFirst()
            .orElse(null);

        if (report == null) {
            return "redirect:/reports";
        }

        String sql = "SELECT * FROM `" + report.viewName() + "`";
        SqlRowSet rowSet = jdbcTemplate.queryForRowSet(sql);
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();

        if (rowSet.getMetaData().getColumnCount() > 0) {
            for (int index = 1; index <= rowSet.getMetaData().getColumnCount(); index++) {
                columns.add(rowSet.getMetaData().getColumnLabel(index));
            }
        }

        while (rowSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (String column : columns) {
                row.put(column, rowSet.getObject(column));
            }
            rows.add(row);
        }

        model.addAttribute("report", report);
        model.addAttribute("columns", columns);
        model.addAttribute("rows", rows);
        model.addAttribute("reports", reports);
        return "reports/view";
    }

    public static record ReportLink(String id, String name, String viewName) {
    }
}
