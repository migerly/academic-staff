package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "scientist_degree")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientistDegree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scientist_degree_id")
    private Integer scientistDegreeId;

    @ManyToOne
    @JoinColumn(name = "scientist_id", nullable = false)
    private Scientist scientist;

    @ManyToOne
    @JoinColumn(name = "degree_type_id", nullable = false)
    private DegreeType degreeType;

    @ManyToOne
    @JoinColumn(name = "field_id", nullable = false)
    private ScientificField scientificField;

    @Column(name = "start_date", nullable = false)
    @Past(message = "Дата має бути в минулому")
    private LocalDate startDate;

    @Column(name = "document_no", nullable = false)
    @Pattern(
            regexp = "d{9}$",
            message = "Документ має складатися з цифер"
    )
    private String documentNo;
}