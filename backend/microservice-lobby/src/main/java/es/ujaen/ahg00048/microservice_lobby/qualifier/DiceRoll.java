package es.ujaen.ahg00048.microservice_lobby.qualifier;

import es.ujaen.ahg00048.microservice_lobby.qualifier.validator.DiceRollValidator;
import jakarta.validation.Constraint;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Target(value = {ElementType.FIELD, ElementType.PARAMETER})
@Retention(value = RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DiceRollValidator.class)
public @interface DiceRoll {

}
