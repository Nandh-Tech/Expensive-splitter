package com.nandha.expensesplitter.controller;

import com.nandha.expensesplitter.service.ExpenseService;
import org.springframework.web.bind.annotation.CrossOrigin; // <-- This is the import you were missing!
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173") 
@RestController
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping(value = "/api/expenses/process", consumes = "text/plain")
    public List<String> processExpense(@RequestBody String text) {
        return expenseService.processExpense(text);
    }
}