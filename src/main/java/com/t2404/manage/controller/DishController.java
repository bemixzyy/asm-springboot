package com.t2404.manage.controller;

import com.t2404.manage.entity.Dish;
import com.t2404.manage.service.DishService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping(path = "/api/v1/dishes")
public class DishController {

    @Autowired
    private DishService dishService;

    // 🔹 API lấy danh sách món ăn (có lọc, phân trang, sắp xếp)
    @GetMapping
    public ResponseEntity<Page<Dish>> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int limit
    ) {
        Page<Dish> dishes = dishService.findAll(keyword, categoryId, status, minPrice, maxPrice, sortBy, sortDir, page - 1, limit);
        return ResponseEntity.ok(dishes);
    }

    // 🔹 API lấy chi tiết 1 món ăn
    @GetMapping("/{id}")
    public ResponseEntity<Dish> getDishById(@PathVariable Long id) {
        Optional<Dish> dish = dishService.getById(id);
        return dish.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // 🔹 API thêm món ăn mới
    @PostMapping
    public ResponseEntity<?> createDish(@Valid @RequestBody Dish dish, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors().stream()
                            .map(err -> err.getField() + ": " + err.getDefaultMessage())
                            .toList()
            );
        }
        Dish saved = dishService.create(dish);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 🔹 API cập nhật thông tin món ăn
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDish(@PathVariable Long id, @Valid @RequestBody Dish updatedDish, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors().stream()
                            .map(err -> err.getField() + ": " + err.getDefaultMessage())
                            .toList()
            );
        }
        Optional<Dish> dish = dishService.update(id, updatedDish);
        return dish.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // 🔹 API xoá mềm món ăn (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> softDelete(@PathVariable Long id) {
        boolean deleted = dishService.softDelete(id);
        if (deleted)
            return ResponseEntity.ok("Dish deleted successfully");
        else
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Dish not found");
    }
}
