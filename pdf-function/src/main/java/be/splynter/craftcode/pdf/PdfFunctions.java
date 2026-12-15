package be.splynter.craftcode.pdf;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;
import java.util.function.Function;

/**
 * The serverless function. The platform (AWS Lambda with an SQS trigger; locally LocalQueueTrigger)
 * calls it with the body of one queue message and stores the result in blob storage.
 */
@Configuration
public class PdfFunctions {

	@Bean
	public Function<String, PdfDocument> renderInvoicePdf(InvoicePdfRenderer renderer, JsonMapper json, Validator validator) {
		return message -> {
			// Do not trust the message, even if it "comes from our own API": validate before use, reject, do not repair.
			PdfJob job = json.readValue(message, PdfJob.class);
			Set<ConstraintViolation<PdfJob>> violations = validator.validate(job);
			if (!violations.isEmpty()) {
				throw new ConstraintViolationException(violations);
			}
			return new PdfDocument("pdfs/" + job.orgId() + "/" + job.number() + ".pdf", renderer.render(job));
		};
	}
}
