package com.autobots.microsservicos.comum.seguranca;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class ConfiguracaoSeguranca {

    private static final String[] ROTAS_PUBLICAS = { "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**" };

    @Bean
    public SecurityFilterChain cadeiaDeSeguranca(HttpSecurity http, @Value("${jwt.secret}") String segredo)
            throws Exception {
        RespostaErroSeguranca respostaErro = new RespostaErroSeguranca();
        http.csrf().disable()
                .httpBasic().disable()
                .formLogin().disable()
                .logout().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers(ROTAS_PUBLICAS).permitAll()
                .anyRequest().hasAnyRole("ADMINISTRADOR", "GERENTE")
                .and()
                .exceptionHandling().authenticationEntryPoint(respostaErro).accessDeniedHandler(respostaErro)
                .and()
                .addFilterBefore(new FiltroJwt(segredo), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
