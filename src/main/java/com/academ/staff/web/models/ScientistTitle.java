package com.academ.staff.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "scientist_title")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientistTitle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scientist_title_id")
    private Integer scientistTitleId;

    @ManyToOne
    @JoinColumn(name = "scientist_id", nullable = false)
    private Scientist scientist;

    @ManyToOne
    @JoinColumn(name = "title_type_id", nullable = false)
    private TitleType titleType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "document_no")
    @Pattern(
            regexp = "d{9}$",
            message = "Документ має складатися з цифер"
    )
    private String documentNo;
}