package dev.excelhunt.excel;
import jakarta.servlet.DispatcherType;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Spring Security 6+ 移除了 WebSecurityConfigurerAdapter，改用 SecurityFilterChain bean。
    // 驗證來源不必再手動設定：CustomUserDetailsService（@Service）與下方的 passwordEncoder()
    // 各只有一個 bean，Spring Security 會自動用它們組出 DaoAuthenticationProvider。
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/login/style.css", "/main/icon.ico", "/error/style.css").permitAll()
                        .anyRequest()
                        .authenticated())
                .formLogin(form -> form
                        .loginPage("/login") // 指定自定義登入頁面的URL
                        .loginProcessingUrl("/login") // 登入表單提交路徑
                        .defaultSuccessUrl("/control", true) // 登入成功後的重定向URL
                        .permitAll());
        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
