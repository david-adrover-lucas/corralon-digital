package com.corralon_digital.corralon_digital.config;

import com.corralon_digital.corralon_digital.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return email -> usuarios.findFirstByEmailIgnoreCase(email)
                .map(usuario -> User.withUsername(usuario.getEmail())
                        .password(usuario.getPasswordHash())
                        .authorities("ROLE_" + usuario.getRol().getNombre())
                        .disabled(!"ACTIVO".equalsIgnoreCase(usuario.getEstado())
                                && !("PROVEEDOR".equalsIgnoreCase(usuario.getRol().getNombre())
                                && java.util.List.of("PENDIENTE_APROBACION", "RECHAZADO")
                                        .contains(java.util.Objects.toString(usuario.getEstado(), "")
                                                .toUpperCase(java.util.Locale.ROOT))))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var csrfHandler = new CsrfTokenRequestAttributeHandler();
        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.csrfTokenRequestHandler(csrfHandler))
                .securityContext(context -> context.securityContextRepository(securityContextRepository()))
                .sessionManagement(session -> session.sessionCreationPolicy(
                        org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/registro", "/auth/login", "/auth/csrf", "/auth/admin-inicial").permitAll()
                        .requestMatchers("/auth/session", "/auth/logout").authenticated()
                        .requestMatchers("/perfil/ofertas", "/perfil/ofertas/**").hasRole("PROVEEDOR")
                        .requestMatchers("/catalogo/ofertas").hasRole("COMPRADOR")
                        .requestMatchers("/flujo/comprador/**").hasRole("COMPRADOR")
                        .requestMatchers("/flujo/proveedor/**").hasRole("PROVEEDOR")
                        .requestMatchers("/perfil/promociones/**").hasRole("PROVEEDOR")
                        .requestMatchers("/soporte/**").authenticated()
                        .requestMatchers("/perfil/**").authenticated()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/usuarios/**", "/empresas/**", "/roles/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/productos/**", "/categorias-material/**", "/unidades-medida/**")
                            .hasAnyRole("COMPRADOR", "PROVEEDOR", "ADMIN")
                        .requestMatchers("/productos/**", "/categorias-material/**", "/unidades-medida/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/beneficios/**").hasAnyRole("PROVEEDOR", "ADMIN")
                        .requestMatchers("/beneficios/**").hasRole("ADMIN")
                        .requestMatchers("/listas-materiales/**", "/items-lista/**", "/solicitudes-cotizacion/**",
                                "/cotizaciones-proveedor/**", "/items-cotizacion/**").hasRole("ADMIN")
                        .requestMatchers("/pedidos/**", "/items-orden/**", "/ordenes-proveedor/**").hasRole("ADMIN")
                        .requestMatchers("/planos/**", "/pagos/**").hasAnyRole("COMPRADOR", "ADMIN")
                        .requestMatchers("/ofertas-proveedor/**", "/envios/**",
                                "/historial-estado-orden/**", "/transportistas/**")
                            .hasAnyRole("PROVEEDOR", "ADMIN")
                        .requestMatchers("/resenas/**").hasAnyRole("COMPRADOR", "PROVEEDOR", "ADMIN")
                        .anyRequest().hasRole("ADMIN"))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        (request, response, exception) -> response.sendError(401)))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)));
        return http.build();
    }
}
