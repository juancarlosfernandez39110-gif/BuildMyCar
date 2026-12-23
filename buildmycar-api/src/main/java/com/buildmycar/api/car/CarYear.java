package com.buildmycar.api.car;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Year;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** Desde el primer automóvil (1886) hasta el año que viene, porque los modelos salen a la venta antes de su año. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CarYear.Validator.class)
@interface CarYear {

	String message();

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	class Validator implements ConstraintValidator<CarYear, Integer> {

		private static final int FIRST_CAR_YEAR = 1886;

		@Override
		public boolean isValid(Integer value, ConstraintValidatorContext context) {
			return value == null || (value >= FIRST_CAR_YEAR && value <= Year.now().getValue() + 1);
		}
	}
}
