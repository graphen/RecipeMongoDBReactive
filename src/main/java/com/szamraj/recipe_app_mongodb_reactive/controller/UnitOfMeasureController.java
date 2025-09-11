package com.szamraj.recipe_app_mongodb_reactive.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;

import com.szamraj.recipe_app_mongodb_reactive.command.UnitOfMeasureCommand;
import com.szamraj.recipe_app_mongodb_reactive.service.UnitOfMeasureService;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Slf4j
@Controller
@RequestMapping("/unitsofmeasure")
public class UnitOfMeasureController {

    private final UnitOfMeasureService service;

    public UnitOfMeasureController(UnitOfMeasureService service) {
        this.service = service;
    }

    @GetMapping({"", "/", "/list"})
    public String listUnits(Model model) {
        Flux<UnitOfMeasureCommand> unitsFlux = service.getAllUnitsOfMeasure();
        model.addAttribute("unitsOfMeasure", new ReactiveDataDriverContextVariable(unitsFlux, 1));
        return "unitsofmeasure/list";
    }

    @GetMapping("/{id}")
    public Mono<String> showUnit(@PathVariable String id, Model model) {
        return service.findUnitOfMeasureById(id)
                .zipWith(service.getRecipeIngredientCountForUnitOfMeasure(id))
                .map(tuple -> {
                    model.addAttribute("unitOfMeasure", tuple.getT1());
                    model.addAttribute("usageCount", tuple.getT2());
                    return "unitsofmeasure/detail";
                })
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("unitsofmeasure/error");
                });
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("unitOfMeasure", new UnitOfMeasureCommand());
        model.addAttribute("action", "Create");
        return "unitsofmeasure/form";
    }

    @GetMapping("/{id}/edit")
    public Mono<String> showEditForm(@PathVariable String id, Model model) {
        return service.findUnitOfMeasureById(id)
                .map(unit -> {
                    model.addAttribute("unitOfMeasure", unit);
                    model.addAttribute("action", "Edit");
                    return "unitsofmeasure/form";
                })
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("unitsofmeasure/error");
                });
    }

    @PostMapping
    public Mono<String> saveUnit(@Valid @ModelAttribute("unitOfMeasure") UnitOfMeasureCommand command,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", command.getId() != null ? "Edit" : "Create");
            return Mono.just("unitsofmeasure/form");
        }

        return service.saveUnitOfMeasure(command)
                .map(saved -> "redirect:/unitsofmeasure")
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    model.addAttribute("action", command.getId() != null ? "Edit" : "Create");
                    return Mono.just("unitsofmeasure/form");
                });
    }

    @GetMapping("/{id}/delete")
    public Mono<String> showDeleteConfirmation(@PathVariable String id, Model model) {
        return service.findUnitOfMeasureById(id)
                .zipWith(service.getRecipeIngredientCountForUnitOfMeasure(id))
                .map(tuple -> {
                    model.addAttribute("unitOfMeasure", tuple.getT1());
                    model.addAttribute("usageCount", tuple.getT2());
                    model.addAttribute("canDelete", tuple.getT2() == 0);
                    return "unitsofmeasure/delete";
                })
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("unitsofmeasure/error");
                });
    }

    @PostMapping("/{id}/delete")
    public Mono<String> deleteUnit(@PathVariable String id, Model model) {
        return service.findUnitOfMeasureById(id)
                .flatMap(unit -> service.deleteUnitOfMeasureById(id)
                        .thenReturn(unit.getDescription()))
                .map(desc -> "redirect:/unitsofmeasure")
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("unitsofmeasure/error");
                });
    }
}
