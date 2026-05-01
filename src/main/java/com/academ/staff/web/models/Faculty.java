package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "faculty")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faculty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "faculty_id")
    private Integer facultyId;

    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄє'\\- ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "faculty_name", nullable = false, unique = true)
    private String facultyName;
}