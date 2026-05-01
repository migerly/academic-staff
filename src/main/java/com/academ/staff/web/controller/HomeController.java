package com.academ.staff.web.controller;

import com.academ.staff.web.models.Department;
import com.academ.staff.web.models.Faculty;
import com.academ.staff.web.repository.DepartmentRepository;
import com.academ.staff.web.repository.ScientistRepository;
import com.academ.staff.web.repository.FacultyRepository;
import com.academ.staff.web.repository.DegreeTypeRepository;
import com.academ.staff.web.repository.TitleTypeRepository;
import com.academ.staff.web.repository.ScientistDegreeRepository;
import com.academ.staff.web.repository.ScientistTitleRepository;
import com.academ.staff.web.models.DegreeType;
import com.academ.staff.web.models.TitleType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.academ.staff.web.models.Scientist;
import com.academ.staff.web.models.ScientistTitle;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

import com.academ.staff.web.models.ScientistTitle;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    @Autowired
    private DegreeTypeRepository degreeTypeRepository;

    @Autowired
    private TitleTypeRepository titleTypeRepository;

    @Autowired
    private ScientistDegreeRepository scientistDegreeRepository;

    @Autowired
    private ScientistTitleRepository scientistTitleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ScientistRepository scientistRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @GetMapping("/")
    public String home(Model model) {

        List<Department> departments = departmentRepository.findAll();

        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (Department department : departments) {
            labels.add(department.getDepartmentName());
            data.add(scientistRepository.countByDepartment(department));
        }

        model.addAttribute("labels", labels);
        model.addAttribute("data", data);

        List<Faculty> faculties = facultyRepository.findAll();

        List<String> facultyLabels = new ArrayList<>();
        List<Integer> facultyData = new ArrayList<>();

        for (Faculty faculty : faculties) {
            facultyLabels.add(faculty.getFacultyName());
            facultyData.add(scientistRepository.countByDepartmentFaculty(faculty));
        }

        model.addAttribute("facultyLabels", facultyLabels);
        model.addAttribute("facultyData", facultyData);

        List<DegreeType> degreeTypes = degreeTypeRepository.findAll();

        List<String> degreeLabels = new ArrayList<>();
        List<Integer> degreeData = new ArrayList<>();

        for (DegreeType degreeType : degreeTypes) {
            degreeLabels.add(degreeType.getDegreeName());
            degreeData.add(scientistDegreeRepository.countByDegreeType(degreeType));
        }

        model.addAttribute("degreeLabels", degreeLabels);
        model.addAttribute("degreeData", degreeData);

        List<ScientistTitle> allTitles = scientistTitleRepository.findAll();

        Map<Integer, ScientistTitle> currentTitlesByScientist = new HashMap<>();

        for (ScientistTitle title : allTitles) {
            Integer scientistId = title.getScientist().getScientistId();

            if (!currentTitlesByScientist.containsKey(scientistId)) {
                currentTitlesByScientist.put(scientistId, title);
            } else {
                ScientistTitle existingTitle = currentTitlesByScientist.get(scientistId);

                if (title.getStartDate().isAfter(existingTitle.getStartDate())) {
                    currentTitlesByScientist.put(scientistId, title);
                }
            }
        }

        List<TitleType> titleTypes = titleTypeRepository.findAll();

        List<String> titleLabels = new ArrayList<>();
        List<Integer> titleData = new ArrayList<>();

        for (TitleType titleType : titleTypes) {
            int count = 0;

            for (ScientistTitle currentTitle : currentTitlesByScientist.values()) {
                if (currentTitle.getTitleType().getTitleTypeId().equals(titleType.getTitleTypeId())) {
                    count++;
                }
            }

            titleLabels.add(titleType.getTitleName());
            titleData.add(count);
        }

        model.addAttribute("titleLabels", titleLabels);
        model.addAttribute("titleData", titleData);

        model.addAttribute("degreeLabels", degreeLabels);
        model.addAttribute("degreeData", degreeData);

        return "index";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @PostMapping("/access-denied")
    public String accessDeniedPost() {
        return "access-denied";
    }

    @GetMapping("/history")
    public String history(@RequestParam(required = false) String selectedDate,
                          Model model) {

        if (selectedDate == null || selectedDate.isBlank()) {
            return "history";
        }

        LocalDate date = LocalDate.parse(selectedDate);

        if (date.isAfter(LocalDate.now())) {
            model.addAttribute("dateError", "Дата не може бути в майбутньому.");
            model.addAttribute("selectedDate", selectedDate);
            return "history";
        }

        List<Scientist> scientists = scientistRepository.findAll();
        List<Map<String, String>> rows = new ArrayList<>();

        for (Scientist scientist : scientists) {

            String degrees = scientist.getScientistDegrees().stream()
                    .filter(d -> !d.getStartDate().isAfter(date))
                    .map(d -> d.getDegreeType().getDegreeName()
                            + " (" + d.getScientificField().getFieldName() + ")")
                    .distinct()
                    .collect(Collectors.joining(", "));

            String currentTitle = scientist.getScientistTitles().stream()
                    .filter(t -> !t.getStartDate().isAfter(date))
                    .max(Comparator.comparing(ScientistTitle::getStartDate))
                    .map(t -> t.getTitleType().getTitleName())
                    .orElse("");

            if (!degrees.isBlank() || !currentTitle.isBlank()) {
                Map<String, String> row = new HashMap<>();
                row.put("name", scientist.getLastName() + " " + scientist.getFirstName() + " " + scientist.getMiddleName());
                row.put("degrees", degrees.isBlank() ? "—" : degrees);
                row.put("title", currentTitle.isBlank() ? "—" : currentTitle);
                rows.add(row);
            }
        }

        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("rows", rows);

        return "history";
    }
}