package com.academ.staff.web.repository;

import com.academ.staff.web.models.ScientistTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academ.staff.web.models.TitleType;

public interface ScientistTitleRepository extends JpaRepository<ScientistTitle, Integer>{
    int countByTitleType(TitleType titleType);
}
