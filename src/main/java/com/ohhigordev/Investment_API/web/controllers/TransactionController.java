package com.ohhigordev.Investment_API.web.controllers;

import com.ohhigordev.Investment_API.domain.models.Transaction;
import com.ohhigordev.Investment_API.services.TransactionService;
import com.ohhigordev.Investment_API.web.dto.DashBoardDTO;
import com.ohhigordev.Investment_API.web.dto.TransactionRequest;
import com.ohhigordev.Investment_API.web.dto.WalletItemDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transaction") // Define a rota base da API
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    public ResponseEntity<Transaction> create(@RequestBody  @Valid TransactionRequest request){
        // 1. O Controller recebe o JSON e o Spring transforma no nosso Record 'TransactionRequest'
        // 2. O '@Valid' dispara as validações que colocamos no DTO (@Positive, @NotBlank)

        Transaction savedTransaction = service.saveTransaction(request);

        // 3. Retornamos o status 201 (Created) e o objeto salvo no corpo da reposta
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
    }

    @GetMapping("/summary")
    public ResponseEntity<List<WalletItemDTO>> getSummary(){
        return ResponseEntity.ok(service.getWalletSummary());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashBoardDTO> getDashboard(){
        return ResponseEntity.ok(service.getDashboard());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transaction> update(@PathVariable Long id, @Valid @RequestBody TransactionRequest request){
            Transaction update = service.updateTransaction(id, request);
            return ResponseEntity.ok(update);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
