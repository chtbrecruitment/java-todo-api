package com.chtbrecruitment.javatodoapi.controller;

import com.chtbrecruitment.javatodoapi.model.Todo;
import com.chtbrecruitment.javatodoapi.model.TodoPatchRequest;
import com.chtbrecruitment.javatodoapi.model.TodoRequest;
import com.chtbrecruitment.javatodoapi.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/todos")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:5174",
        "http://127.0.0.1:5174"
})
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public List<Todo> getTodos(@RequestParam(required = false) Integer userId) {
        return todoService.getTodos(userId);
    }

    @GetMapping("/{id}")
    public Todo getTodo(@PathVariable Integer id) {
        return todoService.getTodo(id);
    }

    @PostMapping
    public ResponseEntity<Todo> createTodo(@Valid @RequestBody TodoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.createTodo(request));
    }

    @PutMapping("/{id}")
    public Todo replaceTodo(
            @PathVariable Integer id,
            @Valid @RequestBody TodoRequest request) {
        return todoService.replaceTodo(id, request);
    }

    @PatchMapping("/{id}")
    public Todo patchTodo(
            @PathVariable Integer id,
            @Valid @RequestBody TodoPatchRequest request) {
        return todoService.patchTodo(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Integer id) {
        todoService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }
}
