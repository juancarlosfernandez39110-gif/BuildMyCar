package com.buildmycar.api.maintenance;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** Con el tipo OTHER, el nombre es obligatorio: sin él no se sabría de qué se trata. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = Named.Validator.class)
@interface Named {

	String message() default "Escribe de qué se trata";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	interface Item {

		MaintenanceType type();

		String name();
	}

	class Validator implements ConstraintValidator<Named, Item> {

		@Override
		public boolean isValid(Item value, ConstraintValidatorContext context) {
			if (value.type() != MaintenanceType.OTHER || value.name() != null) {
				return true;
			}
			context.disableDefaultConstraintViolation();
			context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
					.addPropertyNode("name")
					.addConstraintViolation();
			return false;
		}
	}
}
