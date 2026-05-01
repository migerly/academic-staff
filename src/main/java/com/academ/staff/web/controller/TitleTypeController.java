package com.academ.staff.web.controller;

import com.academ.staff.web.models.TitleType;
import com.academ.staff.web.repository.TitleTypeRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/title-types")
public class TitleTypeController {

    @Autowired
    private TitleTypeRepository titleTypeRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("titleTypes", titleTypeRepository.findAll());
        return "title-types/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("titleType", new TitleType());
        return "title-types/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("titleType") TitleType titleType,
                         BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "title-types/create";
        }

        titleTypeRepository.save(titleType);
        return "redirect:/title-types";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        Optional<TitleType> titleTypeOptional = titleTypeRepository.findById(id);

        if (titleTypeOptional.isEmpty()) {
            return "redirect:/title-types";
        }

        model.addAttribute("titleType", titleTypeOptional.get());
        return "title-types/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<TitleType> titleTypeOptional = titleTypeRepository.findById(id);

        if (titleTypeOptional.isEmpty()) {
            return "redirect:/title-types";
        }

        model.addAttribute("titleType", titleTypeOptional.get());
        return "title-types/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("titleType") TitleType titleType,
                         BindingResult bindingResult) {
        titleType.setTitleTypeId(id);
        if (bindingResult.hasErrors()) {
            return "title-types/edit";
        }

        titleTypeRepository.save(titleType);
        return "redirect:/title-types";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        titleTypeRepository.deleteById(id);
        return "redirect:/title-types";
    }
}