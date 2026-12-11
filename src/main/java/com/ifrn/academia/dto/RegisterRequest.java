package com.ifrn.academia.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class RegisterRequest {

    @NotBlank(message = "Informe o nome.")
    @Size(min = 5, message = "Informe nome e sobrenome.")
    private String name;

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "E-mail inválido.")
    private String email;

    @NotBlank(message = "Informe o celular.")
    @Pattern(regexp = "\\D*(\\d\\D*){10,11}", message = "Celular inválido.")
    private String telephone;

    @NotBlank(message = "Informe o CPF.")
    @CPF(message = "CPF inválido.")
    private String cpf;

    @NotNull(message = "Informe a data de nascimento.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private String plan = "Plus";

    @NotBlank(message = "Selecione um objetivo.")
    private String goal;

    @NotNull(message = "Informe a senha.")
    @Size(min = 8, message = "A senha precisa de pelo menos 8 caracteres.")
    private String password;

    private String confirmPassword;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}