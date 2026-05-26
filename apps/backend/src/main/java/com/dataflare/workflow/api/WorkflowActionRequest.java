package com.dataflare.workflow.api;

import com.dataflare.workflow.application.WorkflowActionCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkflowActionRequest(
    @NotBlank(message = "Justification is required.")
    @Size(max = 2000, message = "Justification must be at most 2000 characters.")
    String justification
) {
    public WorkflowActionCommand toCommand() {
        return new WorkflowActionCommand(justification);
    }
}