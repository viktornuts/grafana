package com.metrics_project.client;

import com.metrics_project.dto.AuthRequest;
import com.metrics_project.dto.AuthResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuthClient {

    private final RestClient inno;            // клиент для https://sfera.inno.local
    private final RestClient slm;             // клиент для https://sfera-t1.ru

    private final String innoAuthPath;        // путь авторизации для INNO
    private final String slmAuthPath;         // путь авторизации для SLM

    public AuthClient(@Qualifier("restClient_inno") RestClient inno,
                      @Qualifier("restClient_slm")  RestClient slm,
                      @Value("${clients.inno.auth-path:/api/auth/login}") String innoAuthPath,
                      @Value("${clients.slm.auth-path:/api/auth/login}")  String slmAuthPath) {
        this.inno = inno;
        this.slm = slm;
        this.innoAuthPath = innoAuthPath;
        this.slmAuthPath  = slmAuthPath;
    }

    /** Публичный метод: логин в INNO-контур */
    public String loginInno(String username, String password) {
        return doLoginInno(username, password);
    }

    /** Публичный метод: логин в SLM-контур */
    public String loginSlm(String username, String password) {
        return doLoginSlm(username, password);
    }

    /** PRIVATE: реализация логина для INNO — свой RestClient + свой путь */
    private String doLoginInno(String username, String password) {
        var req = new AuthRequest(username, password);
        var resp = inno.post()
                .uri(innoAuthPath)
                .body(req)
                .retrieve()
                .body(AuthResponse.class);

        if (resp == null || resp.accessToken() == null) {
            throw new IllegalStateException("INNO: access_token не получен");
        }
        return resp.accessToken();
    }

    /** PRIVATE: реализация логина для SLM — свой RestClient + свой путь */
    private String doLoginSlm(String username, String password) {
        var req = new AuthRequest(username, password);
        var resp = slm.post()
                .uri(slmAuthPath)
                .body(req)
                .retrieve()
                .body(AuthResponse.class);

        if (resp == null || resp.accessToken() == null) {
            throw new IllegalStateException("SLM: access_token не получен");
        }
        return resp.accessToken();
    }
}