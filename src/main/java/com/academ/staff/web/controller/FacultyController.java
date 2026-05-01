package com.academ.staff.web.controller;

import com.academ.staff.web.models.Faculty;
import com.academ.staff.web.repository.FacultyRepository;
import com.academ.staff.web.repository.DepartmentRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/faculties")
public class    FacultyController {

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("faculties", facultyRepository.findAll());
        return "faculties/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("faculty", new Faculty());
        return "faculties/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("faculty") Faculty faculty,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "faculties/create";
        }

        facultyRepository.save(faculty);
        return "redirect:/faculties";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        Optional<Faculty> facultyOptional = facultyRepository.findById(id);

        if (facultyOptional.isEmpty()) {
            return "redirect:/faculties";
        }

        model.addAttribute("faculty", facultyOptional.get());
        return "faculties/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<Faculty> facultyOptional = facultyRepository.findById(id);

        if (facultyOptional.isEmpty()) {
            return "redirect:/faculties";
        }

        model.addAttribute("faculty", facultyOptional.get());
        return "faculties/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("faculty") Faculty faculty,
                         BindingResult bindingResult) {
        faculty.setFacultyId(id);
        if (bindingResult.hasErrors()) {
            return "faculties/edit";
        }

        facultyRepository.save(faculty);
        return "redirect:/faculties";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, Model model) {
        Optional<Faculty> facultyOptional = facultyRepository.findById(id);

        if (facultyOptional.isEmpty()) {
            return "redirect:/faculties";
        }

        Faculty faculty = facultyOptional.get();

        if (departmentRepository.existsByFaculty(faculty)) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("deleteError", "Неможливо видалити факультет, оскільки з ним пов’язані кафедри.");
            return "faculties/index";
        }

        facultyRepository.deleteById(id);
        return "redirect:/faculties";
    }
}