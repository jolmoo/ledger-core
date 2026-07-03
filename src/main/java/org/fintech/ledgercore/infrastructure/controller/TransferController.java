package org.fintech.ledgercore.infrastructure.controller;


import org.fintech.ledgercore.application.dto.TransferRequest;
import org.fintech.ledgercore.application.dto.TransferResponse;
import org.fintech.ledgercore.application.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransferController {

    private final TransferService transferService;


    public TransferController(TransferService transferService){
        this.transferService = transferService;
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> createTransfer(@RequestBody TransferRequest request){
        TransferResponse response = transferService.executeTransfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
