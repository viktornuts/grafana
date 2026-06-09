package com.metrics_project.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clients")
public class ClientsProperties {

    private ClientProperties inno;
    private ClientProperties slm;

    public ClientProperties getInno() {
        return inno;
    }

    public void setInno(ClientProperties inno) {
        this.inno = inno;
    }

    public ClientProperties getSlm() {
        return slm;
    }

    public void setSlm(ClientProperties slm) {
        this.slm = slm;
    }

    public static class ClientProperties {
        private String baseUrl;
        private String authPath;
        private String username;
        private String password;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getAuthPath() {
            return authPath;
        }

        public void setAuthPath(String authPath) {
            this.authPath = authPath;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
