package be.splynter.craftcode.pdf;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The event on the queue: "render the PDF of this invoice".
 * The Invoice API puts it there; a customer that wants its logo on the PDF gets a logoUrl.
 * <p>
 * Do not trust it: anyone who can write to the queue (or replay the dead-letter queue) controls it.
 * Every field is validated before use; an invalid event is rejected, not repaired.
 * {@code orgId} and {@code number} end up in the blob path, so they may contain no {@code /}, {@code \} or {@code ..}.
 */
public record PdfJob(
		@NotNull @Positive Long invoiceId,
		@NotBlank @Pattern(regexp = "[a-z0-9][a-z0-9-]{0,39}") String orgId,
		@NotBlank @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9-]{0,39}") String number,
		@NotBlank @Size(max = 200) String customerName,
		@NotBlank @Pattern(regexp = "\\d{1,12}(\\.\\d{2})?") String amount,
		@NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String dueDate,
		@Size(max = 2000) String notes,
		@Size(max = 500) String logoUrl,
		@NotBlank @Size(max = 100) String requestedBy) {
}
