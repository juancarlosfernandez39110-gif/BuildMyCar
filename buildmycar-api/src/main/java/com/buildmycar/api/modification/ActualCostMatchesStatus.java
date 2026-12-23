package com.buildmycar.api.modification;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** El coste real es obligatorio si la pieza está comprada o instalada, y no se admite si solo está planificada. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ActualCostMatchesStatus.Validator.class)
@interface ActualCostMatchesStatus {

	String message() default "El coste real no corresponde al estado";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	class Validator implements ConstraintValidator<ActualCostMatchesStatus, ModificationRequest> {

		@Override
		public boolean isValid(ModificationRequest value, ConstraintValidatorContext context) {
			if (value.status() == null) {
				return true;
			}
			if (value.status().requiresActualCost() && value.actualCost() == null) {
				return reject(context, "Indica el coste real de la pieza (puede ser 0)");
			}
			if (value.status() == ModificationStatus.PLANNED && value.actualCost() != null) {
				return reject(context, "Una pieza planificada todavía no tiene coste real");
			}
			return true;
		}

		private static boolean reject(ConstraintValidatorContext context, String message) {
			context.disableDefaultConstraintViolation();
			context.buildConstraintViolationWithTemplate(message)
					.addPropertyNode("actualCost")
					.addConstraintViolation();
			return false;
		}
	}
}
