package com.beautyshop.config;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTroChung_Service;
import com.beautyshop.service.HoTro_Service;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.messaging.web.csrf.XorCsrfChannelInterceptor;
import org.springframework.security.messaging.web.socket.server.CsrfTokenHandshakeInterceptor;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Configuration(proxyBeanMethods = false)
@EnableWebSocketMessageBroker
public class HoTroSocket_Config implements WebSocketMessageBrokerConfigurer {
    private static final String PHIEN_HO_TRO_CHUNG = HoTroSocket_Config.class.getName() + ".liveSession";
    private static final Pattern PHONG_CHUNG = Pattern.compile(Pattern.quote(HoTroChung_Service.KENH_PHONG)
        + "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");
    private final ObjectProvider<HoTro_Service> support;
    private final ObjectProvider<HoTroChung_Service> hoTroChung;
    private final XorCsrfChannelInterceptor csrf = new XorCsrfChannelInterceptor();
    private final String[] origins;

    HoTroSocket_Config(ObjectProvider<HoTro_Service> support, ObjectProvider<HoTroChung_Service> hoTroChung,
                      @Value("${app.support.allowed-origins}") Set<String> origins) {
        this.support = support;
        this.hoTroChung = hoTroChung;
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
        registry.addEndpoint("/live-support-socket").setAllowedOrigins(origins)
            .addInterceptors(new PhienHoTroChung(), new CsrfTokenHandshakeInterceptor());
    }

    @Override public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic/support", "/topic/live-support");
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
                Map<String, Object> attributes = header.getSessionAttributes();
                if (attributes != null && attributes.get(PHIEN_HO_TRO_CHUNG) instanceof HttpSession session) {
                    return kiemTraHoTroChung(message, channel, header, session);
                }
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

    private Message<?> kiemTraHoTroChung(Message<?> message, MessageChannel channel, StompHeaderAccessor header,
                                         HttpSession session) {
        return switch (header.getCommand()) {
            case CONNECT, STOMP -> {
                PhienNguoiDung phien = phienDangHoatDong(header, session);
                try {
                    csrf.preSend(message, channel);
                } catch (CsrfException invalid) {
                    throw new AccessDeniedException("Mã xác thực kết nối hỗ trợ không hợp lệ.");
                }
                hoTroChung.getObject().kiemKetNoi(phien);
                yield message;
            }
            case SUBSCRIBE -> {
                PhienNguoiDung phien = phienDangHoatDong(header, session);
                String kenh = header.getDestination();
                if (HoTroChung_Service.KENH_INBOX.equals(kenh)) {
                    hoTroChung.getObject().kiemInbox(phien);
                } else if (kenh != null && PHONG_CHUNG.matcher(kenh).matches()) {
                    hoTroChung.getObject().phong(phien, UUID.fromString(kenh.substring(HoTroChung_Service.KENH_PHONG.length())));
                } else {
                    throw new AccessDeniedException("Kênh hỗ trợ không hợp lệ.");
                }
                yield message;
            }
            case UNSUBSCRIBE, DISCONNECT -> message;
            default -> throw new AccessDeniedException("Thao tác kênh không hợp lệ.");
        };
    }

    private static PhienNguoiDung phienDangHoatDong(StompHeaderAccessor header, HttpSession session) {
        PhienNguoiDung phien = principal(header);
        try {
            Object context = session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
            Authentication auth = context instanceof SecurityContext security ? security.getAuthentication() : null;
            if (auth != null && auth.isAuthenticated()
                && auth.getPrincipal() instanceof PhienNguoiDung hienTai
                && hienTai.getMaNguoiDung() == phien.getMaNguoiDung()
                && hienTai.getPhienBanXacThuc() == phien.getPhienBanXacThuc()) return phien;
        } catch (IllegalStateException invalidated) {
            // Phiên HTTP đã bị hủy.
        }
        throw new AccessDeniedException("Phiên hỗ trợ không hợp lệ.");
    }

    private static class PhienHoTroChung implements HandshakeInterceptor {
        @Override
        public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                       WebSocketHandler handler, Map<String, Object> attributes) {
            if (request instanceof ServletServerHttpRequest servlet && request.getHeaders().getOrigin() != null) {
                HttpSession session = servlet.getServletRequest().getSession(false);
                if (session != null) {
                    attributes.put(PHIEN_HO_TRO_CHUNG, session);
                    return true;
                }
            }
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }

        @Override
        public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler handler, Exception exception) {}
    }

    private static PhienNguoiDung principal(StompHeaderAccessor header) {
        if (header.getUser() instanceof Authentication auth && auth.isAuthenticated()
                && auth.getPrincipal() instanceof PhienNguoiDung phien) return phien;
        throw new AccessDeniedException("Phiên hỗ trợ không hợp lệ.");
    }
}
