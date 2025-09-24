package com.farmerpoll.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
        securedEnabled = true,
        jsr250Enabled = true,
        prePostEnabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Override
    public void configure(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder
                .userDetailsService(customUserDetailsService)
                .passwordEncoder(passwordEncoder());
    }

    @Bean(BeanIds.AUTHENTICATION_MANAGER)
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow specific origins in production
        configuration.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:3000",
                "http://localhost:3001",
                "https://farmerpoll.com",
                "https://*.farmerpoll.com"
        ));

        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin",
                "Access-Control-Request-Method", "Access-Control-Request-Headers"
        ));

        configuration.setExposedHeaders(Arrays.asList(
                "Access-Control-Allow-Origin", "Access-Control-Allow-Credentials"
        ));

        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors()
                .configurationSource(corsConfigurationSource())
                .and()
                .csrf()
                .disable()
                .exceptionHandling()
                .authenticationEntryPoint(unauthorizedHandler)
                .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // Public endpoints
                .antMatchers("/",
                        "/favicon.ico",
                        "/**/*.png",
                        "/**/*.gif",
                        "/**/*.svg",
                        "/**/*.jpg",
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js")
                .permitAll()

                // API Documentation
                .antMatchers("/swagger-ui/**",
                        "/swagger-resources/**",
                        "/swagger-ui.html",
                        "/v2/api-docs",
                        "/v3/api-docs/**",
                        "/webjars/**")
                .permitAll()

                // Health and Actuator endpoints
                .antMatchers("/api/health",
                        "/api/health/**",
                        "/actuator/**")
                .permitAll()

                // Authentication endpoints
                .antMatchers("/api/auth/**")
                .permitAll()

                // WebSocket endpoints
                .antMatchers("/ws/**",
                        "/api/websocket/connect")
                .permitAll()

                // Public API endpoints
                .antMatchers(HttpMethod.GET, "/api/polls",
                        "/api/polls/*/results",
                        "/api/polls/featured",
                        "/api/polls/trending",
                        "/api/crops",
                        "/api/crops/featured",
                        "/api/crops/popular",
                        "/api/search/**")
                .permitAll()

                // File access (public files)
                .antMatchers(HttpMethod.GET, "/api/files/public/**",
                        "/api/files/download/**")
                .permitAll()

                // User registration and verification
                .antMatchers(HttpMethod.POST, "/api/auth/register",
                        "/api/auth/register/farmer",
                        "/api/auth/forgot-password",
                        "/api/auth/reset-password")
                .permitAll()

                .antMatchers(HttpMethod.GET, "/api/auth/verify-email",
                        "/api/auth/reset-password/verify",
                        "/api/auth/check-username",
                        "/api/auth/check-email")
                .permitAll()

                // Admin only endpoints
                .antMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // Farmer specific endpoints
                .antMatchers(HttpMethod.POST, "/api/voting/**",
                        "/api/polls/*/vote")
                .hasRole("FARMER")

                // Admin and Moderator endpoints
                .antMatchers(HttpMethod.POST, "/api/polls",
                        "/api/crops")
                .hasAnyRole("ADMIN", "MODERATOR")

                .antMatchers(HttpMethod.PUT, "/api/polls/**",
                        "/api/crops/**")
                .hasAnyRole("ADMIN", "MODERATOR")

                .antMatchers(HttpMethod.DELETE, "/api/polls/**",
                        "/api/crops/**")
                .hasRole("ADMIN")

                // Analytics endpoints
                .antMatchers("/api/analytics/**")
                .hasAnyRole("ADMIN", "MODERATOR")

                // User management (Admin only)
                .antMatchers("/api/users/all",
                        "/api/users/*/verify",
                        "/api/users/*/role",
                        "/api/users/*/status")
                .hasRole("ADMIN")

                // Farmer management
                .antMatchers("/api/farmers/*/verify",
                        "/api/farmers/*/reject",
                        "/api/farmers/*/suspend")
                .hasAnyRole("ADMIN", "MODERATOR")

                // Notification management
                .antMatchers(HttpMethod.POST, "/api/notifications/system",
                        "/api/notifications/send/**")
                .hasRole("ADMIN")

                // All other API endpoints require authentication
                .antMatchers("/api/**")
                .authenticated()

                // Default deny all
                .anyRequest()
                .authenticated();

        // Add JWT security filter
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
    }
}
