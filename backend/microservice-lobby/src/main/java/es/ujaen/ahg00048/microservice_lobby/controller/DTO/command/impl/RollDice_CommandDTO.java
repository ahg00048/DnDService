package es.ujaen.ahg00048.microservice_lobby.controller.DTO.command.impl;

import es.ujaen.ahg00048.microservice_lobby.controller.DTO.command.ACommandDTO;
import es.ujaen.ahg00048.microservice_lobby.controller.DTO.command.CommandType;

import es.ujaen.ahg00048.microservice_lobby.qualifier.DiceRoll;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class RollDice_CommandDTO extends ACommandDTO {
    @DiceRoll
    private int diceType;
    @Min(value = 1)
    @Max(value = 50)
    private int numberOfDice;


    public RollDice_CommandDTO(CommandType type,
                               @DiceRoll int diceType,
                               @Min(value = 1) @Max(value = 50) int numberOfDice) {
        super(type);
        this.diceType = diceType;
        this.numberOfDice = numberOfDice;
    }
}
