package com.buildmycar.api.photo;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** No admite fechas futuras, con un día de margen porque en el país del usuario puede ser ya mañana. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhotoDate.Validator.class)
public @interface PhotoDate {

	String message();

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	class Validator implements ConstraintValidator<PhotoDate, LocalDate> {

		private static final LocalDate FIRST_DATE = LocalDate.of(1886, 1, 1);

		@Override
		public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
			return value == null || (!value.isBefore(FIRST_DATE) && !value.isAfter(LocalDate.now().plusDays(1)));
		}
	}
}
