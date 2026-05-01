package com.academ.staff.web.repository;

import com.academ.staff.web.models.ScientistDegree;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academ.staff.web.models.DegreeType;

public interface ScientistDegreeRepository extends JpaRepository<ScientistDegree, Integer>{
    int countByDegreeType(DegreeType degreeType);
}
