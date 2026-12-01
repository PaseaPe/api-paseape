package com.paseape.apipaseape.infrastructure.security;

import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final IUsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String token = extractBearerToken(request);

        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
            // Se aprovechan los métodos utilitarios de JwtTokenProvider para evitar parsing redundante
            String email = jwtTokenProvider.getEmailFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);
            String roleName = StringUtils.hasText(role) ? role.toUpperCase() : "OWNER";

            if (StringUtils.hasText(email)) {
                String normalizedEmail = email.trim().toLowerCase();
                Usuario usuario = usuarioRepository.findByCorreo(normalizedEmail);
                if (usuario != null && usuario.getUsuarioEstado() != null) {
                    int estadoId = usuario.getUsuarioEstado().getId();
                    if (estadoId == Constant.ID_BLOQUEADO) {
                        escribirErrorAcceso(response, "Tu cuenta se encuentra bloqueada permanentemente.");
                        return;
                    }
                    if (estadoId == Constant.ID_SUSPENDIDO) {
                        boolean esConsultaEstadoSanciones = "GET".equalsIgnoreCase(request.getMethod())
                                && request.getRequestURI() != null
                                && request.getRequestURI().endsWith("/mi-cuenta/estado-sanciones");
                        if (!esConsultaEstadoSanciones) {
                            escribirErrorAcceso(response, "Tu cuenta se encuentra suspendida temporalmente. Consulta el detalle en tu estado de sanciones.");
                            return;
                        }
                    }
                }

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Inyectamos el correo normalizado como Principal para que JpaAuditingConfig lo capture en creado_por / actualizado_por
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            normalizedEmail,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + roleName))
                    );

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("[SECURITY] Contexto autenticado para usuario: {} con rol: ROLE_{}", email, roleName);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void escribirErrorAcceso(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        String safeMsg = mensaje.replace("\"", "\\\"");
        response.getWriter().write("{\"status_code\":403,\"code\":\"" + MessageCodes.ResponseCodeBR04 + "\",\"message\":\"" + safeMsg + "\"}");
    }

    private String extractBearerToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7).trim();
        }
        return null;
    }
}