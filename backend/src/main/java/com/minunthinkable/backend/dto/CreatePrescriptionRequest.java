package com.minunthinkable.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatePrescriptionRequest {

    @NotBlank
    private String prescriptionText;

    private String clinicalNotes;

    public String getPrescriptionText() {
        return prescriptionText;
    }

    public void setPrescriptionText(
            String prescriptionText
    ) {
        this.prescriptionText =
                prescriptionText;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(
            String clinicalNotes
    ) {
        this.clinicalNotes =
                clinicalNotes;
    }
}