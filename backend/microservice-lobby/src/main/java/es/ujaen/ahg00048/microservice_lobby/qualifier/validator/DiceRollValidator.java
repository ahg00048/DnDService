package es.ujaen.ahg00048.microservice_lobby.qualifier.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

import es.ujaen.ahg00048.microservice_lobby.qualifier.DiceRoll;


public class DiceRollValidator implements ConstraintValidator<DiceRoll, Integer> {
    private static final Integer[] _diceRollsAllowed = {4, 6, 8, 10, 12, 20};

    @Override
    public void initialize(DiceRoll constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return Arrays.asList(_diceRollsAllowed).contains(value);
    }
}
