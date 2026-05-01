package com.academ.staff.web.controller;

import com.academ.staff.web.models.ScientificField;
import com.academ.staff.web.repository.ScientificFieldRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/scientific-fields")
public class ScientificFieldController {

    @Autowired
    private ScientificFieldRepository scientificFieldRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("scientificFields", scientificFieldRepository.findAll());
        return "scientific-fields/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("scientificField", new ScientificField());
        return "scientific-fields/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("scientificField") ScientificField scientificField,
                         BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "scientific-fields/create";
        }

        scientificFieldRepository.save(scientificField);
        return "redirect:/scientific-fields";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        Optional<ScientificField> fieldOptional = scientificFieldRepository.findById(id);

        if (fieldOptional.isEmpty()) {
            return "redirect:/scientific-fields";
        }

        model.addAttribute("scientificField", fieldOptional.get());
        return "scientific-fields/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<ScientificField> fieldOptional = scientificFieldRepository.findById(id);

        if (fieldOptional.isEmpty()) {
            return "redirect:/scientific-fields";
        }

        model.addAttribute("scientificField", fieldOptional.get());
        return "scientific-fields/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("scientificField") ScientificField scientificField,
                         BindingResult bindingResult) {
        scientificField.setFieldId(id);
        if (bindingResult.hasErrors()) {
            return "scientific-fields/edit";
        }

        scientificFieldRepository.save(scientificField);
        return "redirect:/scientific-fields";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        scientificFieldRepository.deleteById(id);
        return "redirect:/scientific-fields";
    }
}