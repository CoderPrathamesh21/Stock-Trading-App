package com.trading.marketdataservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


/**
 * How it works:
 * 1. client connects to /websocket endpoint
 * 2. client subscribes to /topic/prices/{symbol}
 * 3. server publishes the updated price to that topic
 * 4. client receives updated prices in real time - no poling needed
 *
 * This is exactly how grow/zerodha stream real time prices
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        //topics prefixed with /topic -> broadcasts to all subscriber
        registry.enableSimpleBroker("/topic");

        //application destination prefix
        //client messages to /app/** are routed to messageMapping methods
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        //websocket endpoints - client connects here
        //sockjs fallback for browsers that don't support websocket
        registry.addEndpoint("/ws").setAllowedOrigins("*").withSockJS();

    }




}
