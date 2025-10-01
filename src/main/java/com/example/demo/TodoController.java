package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TodoController {

    @Autowired
    private TodoService todoService;

    @GetMapping("/")
    public String home() {
        return "redirect:/todos";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/todos")
    public String getTodos(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        List<Todo> todos = todoService.getAllTodosByUsername(username);
        model.addAttribute("todos", todos);
        model.addAttribute("username", username);
        return "todos";
    }

    @PostMapping("/todos")
    public String createTodo(@AuthenticationPrincipal UserDetails userDetails,
                            @RequestParam String title,
                            @RequestParam(required = false) String description) {
        String username = userDetails.getUsername();
        Todo todo = new Todo(title, description, username);
        todoService.createTodo(todo);
        return "redirect:/todos";
    }

    @PostMapping("/todos/{id}/toggle")
    public String toggleTodo(@PathVariable Long id) {
        todoService.toggleComplete(id);
        return "redirect:/todos";
    }

    @PostMapping("/todos/{id}/delete")
    public String deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return "redirect:/todos";
    }
}
