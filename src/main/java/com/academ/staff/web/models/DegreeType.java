package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "degree_type")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DegreeType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "degree_type_id")
    private Integer degreeTypeId;

    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄє'\\- ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "degree_name", nullable = false, unique = true)
    private String degreeName;

    @Column(name = "level", nullable = false)
    private Integer level;
}