package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "title_type")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TitleType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "title_type_id")
    private Integer titleTypeId;

    @Pattern(
            regexp = "^[A-Za-zА-Яа-яІіЇїЄє'\\- ]+$",
            message = "Поле може містити лише літери"
    )
    @Column(name = "title_name", nullable = false, unique = true)
    private String titleName;
}