package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 認証設定 - インメモリでユーザーを定義
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            .withUser("user")
            .password(passwordEncoder().encode("password"))
            .roles("USER")
            .and()
            .withUser("admin")
            .password(passwordEncoder().encode("admin"))
            .roles("USER", "ADMIN");
    }

    /**
     * 認可設定 - Spring Security 5.3の古い方式
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 認可設定
            .authorizeRequests()
                .antMatchers("/", "/login", "/css/**", "/js/**").permitAll()
                .antMatchers("/h2-console/**").permitAll() // H2コンソール用
                .anyRequest().authenticated()
                .and()
            // ログインページ設定
            .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/todos", true)
                .permitAll()
                .and()
            // ログアウト設定
            .logout()
                .logoutSuccessUrl("/login?logout")
                .permitAll()
                .and()
            // H2コンソール用の設定
            .csrf().ignoringAntMatchers("/h2-console/**")
                .and()
            .headers().frameOptions().sameOrigin();
    }
}
