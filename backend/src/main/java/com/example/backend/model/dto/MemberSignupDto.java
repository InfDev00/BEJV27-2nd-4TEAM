package com.example.backend.model.dto;


import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class MemberSignupDto {

    private String email;
    private String password;
    private String name;
    private String nickname;
    private String gender;
    private LocalDate birthDate;
    private String phone;

}
