package com.academ.staff.web.controller;

import com.academ.staff.web.models.Department;
import com.academ.staff.web.repository.DepartmentRepository;
import com.academ.staff.web.repository.FacultyRepository;
import com.academ.staff.web.repository.ScientistRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ScientistRepository scientistRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "departments/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("faculties", facultyRepository.findAll());
        return "departments/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("department") Department department,
                         BindingResult bindingResult,
                         Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("faculties", facultyRepository.findAll());
            return "departments/create";
        }

        departmentRepository.save(department);
        return "redirect:/departments";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        Optional<Department> departmentOptional = departmentRepository.findById(id);

        if (departmentOptional.isEmpty()) {
            return "redirect:/departments";
        }

        model.addAttribute("department", departmentOptional.get());
        return "departments/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<Department> departmentOptional = departmentRepository.findById(id);

        if (departmentOptional.isEmpty()) {
            return "redirect:/departments";
        }

        model.addAttribute("department", departmentOptional.get());
        model.addAttribute("faculties", facultyRepository.findAll());
        return "departments/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("department") Department department,
                         BindingResult bindingResult,
                         Model model) {
        department.setDepartmentId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("faculties", facultyRepository.findAll());
            return "departments/edit";
        }

        departmentRepository.save(department);
        return "redirect:/departments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, Model model) {
        Optional<Department> departmentOptional = departmentRepository.findById(id);

        if (departmentOptional.isEmpty()) {
            return "redirect:/departments";
        }

        Department department = departmentOptional.get();

        if (scientistRepository.existsByDepartment(department)) {
            model.addAttribute("departments", departmentRepository.findAll());
            model.addAttribute("deleteError", "Неможливо видалити кафедру, оскільки з нею пов’язані науковці.");
            return "departments/index";
        }

        departmentRepository.deleteById(id);
        return "redirect:/departments";
    }
}