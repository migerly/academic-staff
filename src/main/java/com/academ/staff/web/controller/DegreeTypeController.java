package com.academ.staff.web.controller;

import com.academ.staff.web.models.DegreeType;
import com.academ.staff.web.repository.DegreeTypeRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/degree-types")
public class DegreeTypeController {

    @Autowired
    private DegreeTypeRepository degreeTypeRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("degreeTypes", degreeTypeRepository.findAll());
        return "degree-types/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("degreeType", new DegreeType());
        return "degree-types/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("degreeType") DegreeType degreeType,
                         BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "degree-types/create";
        }

        degreeTypeRepository.save(degreeType);
        return "redirect:/degree-types";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        Optional<DegreeType> degreeTypeOptional = degreeTypeRepository.findById(id);

        if (degreeTypeOptional.isEmpty()) {
            return "redirect:/degree-types";
        }

        model.addAttribute("degreeType", degreeTypeOptional.get());
        return "degree-types/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<DegreeType> degreeTypeOptional = degreeTypeRepository.findById(id);

        if (degreeTypeOptional.isEmpty()) {
            return "redirect:/degree-types";
        }

        model.addAttribute("degreeType", degreeTypeOptional.get());
        return "degree-types/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("degreeType") DegreeType degreeType,
                         BindingResult bindingResult) {
        degreeType.setDegreeTypeId(id);
        if (bindingResult.hasErrors()) {
            return "degree-types/edit";
        }

        degreeTypeRepository.save(degreeType);
        return "redirect:/degree-types";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        degreeTypeRepository.deleteById(id);
        return "redirect:/degree-types";
    }
}