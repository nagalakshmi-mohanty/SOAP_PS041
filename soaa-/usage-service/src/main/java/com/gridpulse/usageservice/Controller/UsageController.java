
package com.gridpulse.usageservice.Controller;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.gridpulse.usageservice.entity.Usage;
import com.gridpulse.usageservice.repository.UsageRepository;

@RestController
@RequestMapping("/usage")
public class UsageController {

    private final UsageRepository usageRepository;

    public UsageController(UsageRepository usageRepository) {
        this.usageRepository = usageRepository;
    }

    // VALIDATION METHOD
    private void validateUsage(Usage usage) {

        System.out.println("CUSTOM VALIDATION METHOD HIT");

        // Validate meter number
        if (usage.getMeterNumber() == null ||
            !usage.getMeterNumber().matches("M[0-9]+")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid meter number. Example: M101"
            );
        }

        // Validate username
        if (usage.getUsername() == null ||
            usage.getUsername().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Username is required"
            );
        }

        // Validate units consumed
        if (usage.getUnitsConsumed() == null ||
            !Double.isFinite(usage.getUnitsConsumed()) ||
            usage.getUnitsConsumed() < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Units consumed must be zero or greater"
            );
        }

        // Validate date format
        if (usage.getDate() == null ||
            !usage.getDate().matches("\\d{4}-\\d{2}-\\d{2}")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Date must be in YYYY-MM-DD format"
            );
        }
    }

    // GET ALL USAGE
    @GetMapping
    public List<Usage> getAllUsage() {
        return usageRepository.findAll();
    }

    // GET USAGE BY ID
    @GetMapping("/{id}")
    public Usage getUsageById(@PathVariable Long id) {

        return usageRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usage record not found"
                ));
    }

    // CREATE USAGE WITH VALIDATION
    @PostMapping
    public Usage createUsage(@RequestBody Usage usage) {

        validateUsage(usage);

        return usageRepository.save(usage);
    }

    // UPDATE USAGE WITH VALIDATION
    @PutMapping("/{id}")
    public Usage updateUsage(
            @PathVariable Long id,
            @RequestBody Usage usage) {

        validateUsage(usage);

        Usage existing = usageRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usage record not found"
                ));

        existing.setMeterNumber(usage.getMeterNumber());
        existing.setUsername(usage.getUsername());
        existing.setUnitsConsumed(usage.getUnitsConsumed());
        existing.setDate(usage.getDate());

        return usageRepository.save(existing);
    }

    // DELETE USAGE
    @DeleteMapping("/{id}")
    public String deleteUsage(@PathVariable Long id) {

        if (!usageRepository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usage record not found"
            );
        }

        usageRepository.deleteById(id);

        return "Usage record deleted successfully";
    }

    // ELECTRICITY BILL ESTIMATION
    @GetMapping("/{id}/bill")
    public Map<String, Object> calculateBill(
            @PathVariable Long id,
            @RequestParam(defaultValue = "7.0") Double ratePerUnit) {

        if (ratePerUnit == null ||
            !Double.isFinite(ratePerUnit) ||
            ratePerUnit <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Rate must be greater than zero"
            );
        }

        Usage usage = usageRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usage record not found"
                ));

        if (usage.getUnitsConsumed() == null ||
            !Double.isFinite(usage.getUnitsConsumed()) ||
            usage.getUnitsConsumed() < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid electricity consumption"
            );
        }

        BigDecimal bill = BigDecimal
            .valueOf(usage.getUnitsConsumed())
            .multiply(BigDecimal.valueOf(ratePerUnit))
            .setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("meterNumber", usage.getMeterNumber());
        result.put("username", usage.getUsername());
        result.put("unitsConsumed", usage.getUnitsConsumed());
        result.put("ratePerUnit", ratePerUnit);
        result.put("estimatedBill", bill);

        return result;
    }
}
