package es.ujaen.ahg00048.microservice_lobby.controller.DTO.lobby;

import es.ujaen.ahg00048.microservice_lobby.entity.Lobby;
import es.ujaen.ahg00048.microservice_lobby.controller.DTO.lobby.boardGame.BoardDTO;
import es.ujaen.ahg00048.microservice_lobby.entity.PlayerInfo;

import java.util.List;


public record LobbyDTO(String id, String password, BoardDTO board, List<String> users) {
    public LobbyDTO(Lobby lobby) {
        this(lobby.getId(), lobby.getPassword(), new BoardDTO(lobby.getBoard()),
                lobby.getPlayersInfo()
                .stream()
                .map(PlayerInfo::getName)
                .toList());
    }
}
