
package com.gridpulse.usageservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "usage_records")
public class Usage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Meter number is required")
    @Pattern(
        regexp = "^M[0-9]+$",
        message = "Meter number must start with M followed by numbers only (Example: M101)"
    )
    private String meterNumber;

    @NotBlank(message = "Username is required")
    private String username;

    @NotNull(message = "Units consumed is required")
    @PositiveOrZero(message = "Units consumed cannot be negative")
    private Double unitsConsumed;

    @NotBlank(message = "Date is required")
    @Pattern(
        regexp = "^\\d{4}-\\d{2}-\\d{2}$",
        message = "Date must be in YYYY-MM-DD format"
    )
    private String date;

    public Usage() {
    }

    public Long getId() {
        return id;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Double getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(Double unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
