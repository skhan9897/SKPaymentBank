package com.bank.skpaymentbank.controller.admin;

import com.bank.skpaymentbank.entity.Branch;
import com.bank.skpaymentbank.entity.Employee;
import com.bank.skpaymentbank.repository.BranchRepository;
import com.bank.skpaymentbank.repository.EmployeeRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/governance")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class EmployeeBranchController {

    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/branches")
    public ResponseEntity<List<Branch>> getAllBranches() {
        return ResponseEntity.ok(branchRepository.findAll());
    }

    @PostMapping("/branches")
    public ResponseEntity<?> createBranch(@RequestBody Branch branch) {
        Branch saved = branchRepository.save(branch);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }
}
