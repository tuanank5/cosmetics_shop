package com.beautyshop.config;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTro_Service;
import java.net.URI;
import java.util.Set;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

@Configuration(proxyBeanMethods = false)
@EnableWebSocketMessageBroker
public class HoTroSocket_Config implements WebSocketMessageBrokerConfigurer {
    private final ObjectProvider<HoTro_Service> support;
    private final String[] origins;

    HoTroSocket_Config(ObjectProvider<HoTro_Service> support, @Value("${app.support.allowed-origins}") Set<String> origins) {
        this.support = support;
        this.origins = origins.stream().map(HoTroSocket_Config::origin).toArray(String[]::new);
    }

    private static String origin(String value) {
        URI uri = URI.create(value);
        if (!Set.of("http","https").contains(uri.getScheme()) || uri.getHost()==null || uri.getUserInfo()!=null
                || !uri.getPath().isEmpty() || uri.getQuery()!=null || uri.getFragment()!=null) {
            throw new IllegalArgumentException("Origin WS hỗ trợ không hợp lệ.");
        }
        return value;
    }

    @Override public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/support-socket").setAllowedOrigins(origins);
    }

    @Override public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic/support");
        registry.setApplicationDestinationPrefixes("/staff");
    }

    @Override public void configureWebSocketTransport(WebSocketTransportRegistration transport) {
        transport.setMessageSizeLimit(4096).setSendBufferSizeLimit(16384).setSendTimeLimit(5000)
            .setTimeToFirstMessage(5000);
    }

    @Override public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override public Message<?> preSend(Message<?> message, MessageChannel channel) {
                var header = MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
                if (header == null || header.getCommand()==null) return message;
                return switch (header.getCommand()) {
                    case CONNECT, STOMP -> {
                        principal(header);
                        yield message;
                    }
                    case SUBSCRIBE -> {
                        String destination = header.getDestination();
                        if (destination == null || !destination.matches("/topic/support/[1-9][0-9]{0,17}"))
                            throw new AccessDeniedException("Kênh không hợp lệ.");
                        support.getObject().hoSo(principal(header),Long.parseLong(destination.substring(15)));
                        yield message;
                    }
                    case UNSUBSCRIBE, DISCONNECT -> message;
                    default -> throw new AccessDeniedException("Thao tác kênh không hợp lệ.");
                };
            }
        });
    }

    private static PhienNguoiDung principal(StompHeaderAccessor header) {
        if (header.getUser() instanceof Authentication auth && auth.isAuthenticated()
                && auth.getPrincipal() instanceof PhienNguoiDung phien) return phien;
        throw new AccessDeniedException("Phiên hỗ trợ không hợp lệ.");
    }
}
