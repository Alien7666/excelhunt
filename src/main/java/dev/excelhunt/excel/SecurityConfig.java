package dev.excelhunt.excel;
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
                        .requestMatchers("/","/search"
                                ,"/css/**", "/js/**", "/images/**","/ico/**"
                                ,"/main/**","/main/icon.ico","/main/style.css","/main/bk.css"
                                ,"/login/**","/login/icon.ico","/login/css"
                                ,"/error/**","/error/icon.ico","/error/css"
                                ,"/login","/login/style.css","/login/icon.ico"
                                ,"/change-pwd/**","/change-pwd/icon.ico","/change-pwd/css"
                                ,"/**"
                                ,"/update-link"
                                ,"/test"
                        )// 允許這些端點可以被匿名訪問
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .formLogin(form -> form
                        .loginPage("/login") // 指定自定義登入頁面的URL
                        .loginProcessingUrl("/login") // 登入表單提交路徑
                        .defaultSuccessUrl("/control", true) // 登入成功後的重定向URL
//                        .successHandler(successHandler)
//                        .failureHandler(failureHandler)
                        .permitAll());
        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
