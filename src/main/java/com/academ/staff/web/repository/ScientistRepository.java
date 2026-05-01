package com.academ.staff.web.repository;
import com.academ.staff.web.models.Faculty;

import com.academ.staff.web.models.Department;
import com.academ.staff.web.models.Scientist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScientistRepository extends JpaRepository<Scientist, Integer> {
    boolean existsByDepartment(Department department);
    int countByDepartment(Department department);
    int countByDepartmentFaculty(Faculty faculty);
}