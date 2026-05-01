package com.academ.staff.web.repository;

import com.academ.staff.web.models.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academ.staff.web.models.Faculty;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Integer>{
    boolean existsByFaculty(Faculty faculty);
    Optional<Department> findByDepartmentName(String departmentName);
}
