package com.torres.tienda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // BCrypt: hash lento y con "sal" aleatoria, así dos contraseñas iguales no dan el mismo hash
    // y no se puede volver atrás para sacar la contraseña original
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Las reglas se miran de arriba abajo y gana la primera que encaja,
    // por eso las rutas concretas van antes que las generales
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Públicas: inicio, login, registro, páginas de error y el API
                .requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/error").permitAll()
                .requestMatchers("/api/**").permitAll()
                // Los listados del catálogo los ve cualquiera
                .requestMatchers(HttpMethod.GET, "/products", "/categories", "/brands", "/tags").permitAll()
                // Eliminar solo ADMIN
                .requestMatchers("/products/eliminar/**", "/categories/eliminar/**",
                        "/brands/eliminar/**", "/tags/eliminar/**").hasRole("ADMIN")
                // Crear y editar: GESTOR y ADMIN
                .requestMatchers("/products/**", "/categories/**", "/brands/**", "/tags/**")
                        .hasAnyRole("GESTOR", "ADMIN")
                // Hacer pedidos y ver los propios: solo CLIENTE
                .requestMatchers("/pedidos/nuevo", "/pedidos/guardar", "/pedidos/mis").hasRole("CLIENTE")
                // Todos los pedidos y cambiar su estado: GESTOR y ADMIN
                .requestMatchers(HttpMethod.GET, "/pedidos").hasAnyRole("GESTOR", "ADMIN")
                .requestMatchers("/pedidos/*/estado").hasAnyRole("GESTOR", "ADMIN")
                // Detalle y cancelar: cualquiera con sesión; que el pedido sea suyo lo comprueba OrderPolicy
                .requestMatchers("/pedidos/*", "/pedidos/*/cancelar").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            // Formulario de login propio (GET /login lo pinta AuthController; el POST lo procesa Spring)
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll())
            // Usuario con sesión pero sin permiso -> página 403 propia
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"))
            // CSRF sigue activo en toda la web; en el API no hace falta porque es público y solo GET.
            // Así un POST al API llega al controlador y responde 405 en vez de 403
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }
}
