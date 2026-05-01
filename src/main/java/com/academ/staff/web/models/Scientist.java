package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "scientist")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Scientist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scientist_id")
    private Integer scientistId;

    @NotBlank(message = "Прізвище є обов’язковим")
    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄєҐґ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @NotBlank(message = "Ім’я є обов’язковим")
    @Column(name = "first_name", nullable = false)
    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄєҐґ]+$",
            message = "Поле може містити лише літери"
    )
    private String firstName;

    @NotBlank(message = "По батькові є обов’язковим")
    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄєҐґ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "middle_name", nullable = false)
    private String middleName;

    @NotNull(message = "Дата народження є обов’язковою")
    @Past(message = "Дата народження має бути в минулому")
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @NotBlank(message = "Email є обов’язковим")
    @Email(message = "Некоректний формат email")
    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email має бути у форматі example@gmail.com (латиниця, @, домен)"
    )
    @Column(name = "email", nullable = false)
    private String email;

    @NotBlank(message = "Телефон є обов’язковим")
    @Pattern(
            regexp = "^\\+380\\d{9}$",
            message = "Телефон має бути у форматі +380XXXXXXXXX"
    )
    @Column(name = "phone", nullable = false)
    private String phone;

    @NotNull(message = "Кафедра є обов’язковою")
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @OneToMany(mappedBy = "scientist")
    private List<ScientistDegree> scientistDegrees;

    @OneToMany(mappedBy = "scientist")
    private List<ScientistTitle> scientistTitles;
}