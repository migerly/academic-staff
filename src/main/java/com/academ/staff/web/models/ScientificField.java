package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "scientific_field")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientificField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "field_id")
    private Integer fieldId;

    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄє'\\- ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "field_name", nullable = false, unique = true)
    private String fieldName;
}