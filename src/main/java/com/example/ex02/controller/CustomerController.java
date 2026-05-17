package com.example.ex02.controller;

import com.example.ex02.model.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    // 1. API Tạo mới khách hàng (POST)
    // URL: POST /api/customers
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        // Luôn luôn tạo mới, bỏ qua ID nếu client cố tình gửi lên
        customer.setId(nextId.getAndIncrement());
        customers.add(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // 2. API Cập nhật khách hàng (PUT)
    // URL: PUT /api/customers/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        Optional<Customer> existingCustomer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (existingCustomer.isPresent()) {
            // Cập nhật thông tin bản ghi hiện có
            Customer c = existingCustomer.get();
            c.setName(customerDetails.getName());
            c.setEmail(customerDetails.getEmail());
            return new ResponseEntity<>(c, HttpStatus.OK);
        } else {
            // Yêu cầu bài toán: Trả về 404 Not Found nếu không tồn tại
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // API Lấy thông tin khách hàng (Giữ nguyên)
    // URL: GET /api/customers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}