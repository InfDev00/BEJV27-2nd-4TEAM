package com.example.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/chat").withSockJS();
        registry.setPreserveReceiveOrder(true); // 보내는 순서 유지
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // "/app"으로 시작하는 메시지가 message-handling methods로 라우팅 되도록 정의
        registry.setApplicationDestinationPrefixes("/app");
        // "/topic"으로 시작하는 메시지가 메시지 브로커로 라오팅 되어야 한다고 정의
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setPreservePublishOrder(true); // 받는 순서 유지
    }
}
