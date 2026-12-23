package com.buildmycar.api.maintenance;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** Un aviso necesita una fecha o unos kilómetros, y lo que se repite, saber cuándo toca la primera vez. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidSchedule.Validator.class)
@interface ValidSchedule {

	String message() default "Revisa cuándo toca";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	class Validator implements ConstraintValidator<ValidSchedule, ReminderRequest> {

		private static final LocalDate FIRST_DATE = LocalDate.of(1886, 1, 1);
		private static final LocalDate LAST_DATE = LocalDate.of(2199, 12, 31);

		@Override
		public boolean isValid(ReminderRequest value, ConstraintValidatorContext context) {
			context.disableDefaultConstraintViolation();
			boolean valid = true;
			if (value.dueOn() == null) {
				if (value.everyMonths() != null) {
					valid = reject(context, "dueOn", "Indica la fecha en que toca la próxima vez");
				} else if (value.dueKm() == null && value.everyKm() == null) {
					valid = reject(context, "dueOn", "Indica una fecha, unos kilómetros o las dos cosas");
				}
			} else if (value.dueOn().isBefore(FIRST_DATE) || value.dueOn().isAfter(LAST_DATE)) {
				valid = reject(context, "dueOn", "La fecha no es válida");
			}
			if (value.dueKm() == null && value.everyKm() != null) {
				valid = reject(context, "dueKm", "Indica a cuántos kilómetros toca la próxima vez");
			}
			return valid;
		}

		private static boolean reject(ConstraintValidatorContext context, String field, String message) {
			context.buildConstraintViolationWithTemplate(message)
					.addPropertyNode(field)
					.addConstraintViolation();
			return false;
		}
	}
}
