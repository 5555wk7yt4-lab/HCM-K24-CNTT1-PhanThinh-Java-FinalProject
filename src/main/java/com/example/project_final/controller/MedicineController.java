package com.example.project_final.controller;

import com.example.project_final.entity.Medicine;
import com.example.project_final.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("medicines", medicineService.getAll());
        return "admin/medicines/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("medicine")) {
            model.addAttribute("medicine", new Medicine());
        }
        return "admin/medicines/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute("medicine") Medicine medicine) {
        medicineService.create(medicine);
        return "redirect:/admin/medicines";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("medicine", medicineService.getById(id));
        return "admin/medicines/form";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("medicine") Medicine medicine) {
        medicineService.update(id, medicine);
        return "redirect:/admin/medicines";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        medicineService.delete(id);
        return "redirect:/admin/medicines";
    }
}
