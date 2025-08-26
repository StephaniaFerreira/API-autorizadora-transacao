package com.api.transaction_authorizer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContextException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

@RestController
@RequestMapping("/transaction-authorizer")
public class TransactionAuthorizerController {

    @Autowired
    private TransactionAuthorizerService transactionAuthorizerService;
    private Response response;

    @PostMapping
    public Response authorization(@RequestBody Request body){

        response = transactionAuthorizerService.authorization(body);
        return response;
    }
}
