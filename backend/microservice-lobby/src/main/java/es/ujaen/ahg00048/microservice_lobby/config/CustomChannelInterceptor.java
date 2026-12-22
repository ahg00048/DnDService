package es.ujaen.ahg00048.microservice_lobby.config;

import org.jspecify.annotations.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;

import es.ujaen.ahg00048.microservice_lobby.service.LobbyService;


class CustomChannelInterceptor implements ChannelInterceptor {
    private final LobbyService _lobbyService;


    public CustomChannelInterceptor(LobbyService lobbyService) {
        _lobbyService = lobbyService;
    }

    @Override
    public Message<?> preSend(@NonNull Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        StompCommand command = accessor.getCommand();
        String destination = accessor.getDestination();

        if (StompCommand.SUBSCRIBE.equals(command)) {
            String[] splitDestination = destination.split("\\.");

            if (splitDestination.length != 0 && !_lobbyService.isUserInLobby(splitDestination[splitDestination.length - 1], accessor.getUser().getName())) {
                return null;
            }
        } else if (StompCommand.SEND.equals(command)) {
            String topicExchangePrefix = "topic";

            if (destination != null && destination.contains(topicExchangePrefix)) {
                return null;
            }
        }

        return message;
    }
}