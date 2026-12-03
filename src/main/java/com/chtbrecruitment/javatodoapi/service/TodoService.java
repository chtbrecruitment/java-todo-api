package com.chtbrecruitment.javatodoapi.service;

import com.chtbrecruitment.javatodoapi.model.Todo;
import com.chtbrecruitment.javatodoapi.model.TodoPatchRequest;
import com.chtbrecruitment.javatodoapi.model.TodoRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TodoService {

    public List<Todo> getTodos(Integer userId) {
        throw notImplemented();
    }

    public Todo getTodo(Integer id) {
        throw notImplemented();
    }

    public Todo createTodo(TodoRequest request) {
        throw notImplemented();
    }

    public Todo replaceTodo(Integer id, TodoRequest request) {
        throw notImplemented();
    }

    public Todo patchTodo(Integer id, TodoPatchRequest request) {
        throw notImplemented();
    }

    public void deleteTodo(Integer id) {
        throw notImplemented();
    }

    private ResponseStatusException notImplemented() {
        return new ResponseStatusException(
                HttpStatus.NOT_IMPLEMENTED,
                "Todo API implementation is incomplete.");
    }
}
