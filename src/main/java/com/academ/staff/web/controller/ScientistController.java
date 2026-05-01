package com.academ.staff.web.controller;

import com.academ.staff.web.models.*;
import com.academ.staff.web.repository.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;

@Controller
@RequestMapping("/scientists")
public class ScientistController {

    @Autowired
    private ScientistRepository scientistRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ScientificFieldRepository scientificFieldRepository;

    @Autowired
    private DegreeTypeRepository degreeTypeRepository;

    @Autowired
    private TitleTypeRepository titleTypeRepository;

    @Autowired
    private ScientistDegreeRepository scientistDegreeRepository;

    @Autowired
    private ScientistTitleRepository scientistTitleRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("scientists", scientistRepository.findAll());
        return "scientists/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("scientist", new Scientist());
        model.addAttribute("faculties", facultyRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("fields", scientificFieldRepository.findAll());
        return "scientists/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("scientist") Scientist scientist,
                         BindingResult bindingResult,
                         Model model) {

        if (scientist.getBirthDate() != null) {
            int age = java.time.Period.between(scientist.getBirthDate(), java.time.LocalDate.now()).getYears();
            if (age < 23) {
                bindingResult.rejectValue("birthDate", "error.scientist", "Науковець має бути не молодше 23 років");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "scientists/create";
        }

        scientistRepository.save(scientist);
        return "redirect:/scientists";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id,
                          @RequestParam(required = false) Boolean degreeDateError,
                          @RequestParam(required = false) Boolean titleDateError,
                          Model model) {

        Optional<Scientist> scientistOptional = scientistRepository.findById(id);

        if (scientistOptional.isEmpty()) {
            return "redirect:/scientists";
        }

        Scientist scientist = scientistOptional.get();

        model.addAttribute("scientist", scientist);
        model.addAttribute("newScientistDegree", new ScientistDegree());
        model.addAttribute("newScientistTitle", new ScientistTitle());
        model.addAttribute("degreeTypes", degreeTypeRepository.findAll());
        model.addAttribute("titleTypes", titleTypeRepository.findAll());

        model.addAttribute("degreeDateError", degreeDateError != null && degreeDateError);
        model.addAttribute("titleDateError", titleDateError != null && titleDateError);

        return "scientists/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<Scientist> scientistOptional = scientistRepository.findById(id);

        if (scientistOptional.isEmpty()) {
            return "redirect:/scientists";
        }

        model.addAttribute("scientist", scientistOptional.get());
        model.addAttribute("faculties", facultyRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("fields", scientificFieldRepository.findAll());

        return "scientists/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("scientist") Scientist scientist,
                         BindingResult bindingResult,
                         Model model) {

        scientist.setScientistId(id);

        if (scientist.getBirthDate() != null) {
            int age = java.time.Period.between(scientist.getBirthDate(), java.time.LocalDate.now()).getYears();
            if (age < 23) {
                bindingResult.rejectValue("birthDate", "error.scientist", "Науковець має бути не молодше 23 років");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "scientists/edit";
        }

        scientistRepository.save(scientist);
        return "redirect:/scientists";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        scientistRepository.deleteById(id);
        return "redirect:/scientists";
    }

    @PostMapping("/{id}/degrees/add")
    public String addDegree(@PathVariable Integer id,
                            @ModelAttribute("newScientistDegree") ScientistDegree scientistDegree) {

        Optional<Scientist> scientistOptional = scientistRepository.findById(id);
        if (scientistOptional.isEmpty()) {
            return "redirect:/scientists";
        }

        scientistDegree.setScientist(scientistOptional.get());

        if (scientistDegree.getStartDate() == null || scientistDegree.getStartDate().isAfter(java.time.LocalDate.now())) {
            return "redirect:/scientists/" + id + "?degreeDateError=true";
        }

        scientistDegreeRepository.save(scientistDegree);

        return "redirect:/scientists/" + id;
    }

    @PostMapping("/{id}/titles/add")
    public String addTitle(@PathVariable Integer id,
                           @ModelAttribute("newScientistTitle") ScientistTitle scientistTitle) {

        Optional<Scientist> scientistOptional = scientistRepository.findById(id);
        if (scientistOptional.isEmpty()) {
            return "redirect:/scientists";
        }

        scientistTitle.setScientist(scientistOptional.get());

        if (scientistTitle.getStartDate() == null || scientistTitle.getStartDate().isAfter(java.time.LocalDate.now())) {
            return "redirect:/scientists/" + id + "?titleDateError=true";
        }

        scientistTitleRepository.save(scientistTitle);

        return "redirect:/scientists/" + id;
    }

    @GetMapping("/{scientistId}/degrees/{degreeId}/edit")
    public String editDegreeForm(@PathVariable Integer scientistId,
                                 @PathVariable Integer degreeId,
                                 Model model) {

        Optional<ScientistDegree> degreeOptional = scientistDegreeRepository.findById(degreeId);

        if (degreeOptional.isEmpty()) {
            return "redirect:/scientists/" + scientistId;
        }

        model.addAttribute("scientistDegree", degreeOptional.get());
        model.addAttribute("degreeTypes", degreeTypeRepository.findAll());
        model.addAttribute("fields", scientificFieldRepository.findAll());
        model.addAttribute("scientistId", scientistId);

        return "scientists/edit-degree";
    }

    @PostMapping("/{scientistId}/degrees/{degreeId}/edit")
    public String updateDegree(@PathVariable Integer scientistId,
                               @PathVariable Integer degreeId,
                               @ModelAttribute("scientistDegree") ScientistDegree scientistDegree) {

        Optional<Scientist> scientistOptional = scientistRepository.findById(scientistId);

        if (scientistOptional.isEmpty()) {
            return "redirect:/scientists";
        }

        scientistDegree.setScientistDegreeId(degreeId);
        scientistDegree.setScientist(scientistOptional.get());

        scientistDegreeRepository.save(scientistDegree);

        return "redirect:/scientists/" + scientistId;
    }

    @PostMapping("/{scientistId}/degrees/{degreeId}/delete")
    public String deleteDegree(@PathVariable Integer scientistId,
                               @PathVariable Integer degreeId) {

        scientistDegreeRepository.deleteById(degreeId);
        return "redirect:/scientists/" + scientistId;
    }

    @GetMapping("/{scientistId}/titles/{titleId}/edit")
    public String editTitleForm(@PathVariable Integer scientistId,
                                @PathVariable Integer titleId,
                                Model model) {

        Optional<ScientistTitle> titleOptional = scientistTitleRepository.findById(titleId);

        if (titleOptional.isEmpty()) {
            return "redirect:/scientists/" + scientistId;
        }

        model.addAttribute("scientistTitle", titleOptional.get());
        model.addAttribute("titleTypes", titleTypeRepository.findAll());
        model.addAttribute("scientistId", scientistId);

        return "scientists/edit-title";
    }

    @GetMapping("/export")
    public void exportToExcel(HttpServletResponse response) throws Exception {

        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=scientists.xlsx");

        List<Scientist> scientists = scientistRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Scientists");

        Row headerRow = sheet.createRow(0);

        String[] columns = {"ID", "Прізвище", "Ім’я", "Email", "Телефон"};

        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
        }

        int rowNum = 1;

        for (Scientist scientist : scientists) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(scientist.getScientistId());
            row.createCell(1).setCellValue(scientist.getLastName());
            row.createCell(2).setCellValue(scientist.getFirstName());
            row.createCell(3).setCellValue(scientist.getEmail());
            row.createCell(4).setCellValue(scientist.getPhone());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @PostMapping("/import")
    public String importFromExcel(@RequestParam("file") MultipartFile file) throws Exception {

        if (file.isEmpty()) {
            return "redirect:/scientists?importError=true";
        }

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        DataFormatter formatter = new DataFormatter();

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;

            Scientist scientist = new Scientist();

            scientist.setLastName(formatter.formatCellValue(row.getCell(0)));
            scientist.setFirstName(formatter.formatCellValue(row.getCell(1)));
            scientist.setMiddleName(formatter.formatCellValue(row.getCell(2)));

            String birthDateText = formatter.formatCellValue(row.getCell(3));

            if (birthDateText.isEmpty()) {
                return "redirect:/scientists?importError=true";
            }

            scientist.setBirthDate(LocalDate.parse(birthDateText));

            scientist.setEmail(formatter.formatCellValue(row.getCell(4)));
            scientist.setPhone(formatter.formatCellValue(row.getCell(5)));

            String departmentName = formatter.formatCellValue(row.getCell(6));

            Department department = departmentRepository
                    .findByDepartmentName(departmentName)
                    .orElseThrow(() -> new RuntimeException("Кафедру не знайдено: " + departmentName));

            scientist.setDepartment(department);

            scientistRepository.save(scientist);
        }

        workbook.close();

        return "redirect:/scientists";
    }
}