package com.metrics_project.dto;

public record AuthRequest(String username, String password) {
    //тут автоматом создаются аля POJO класс, с геттерами и сеттерами потому что класс record
}
