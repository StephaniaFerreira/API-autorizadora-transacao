package com.api.transaction_authorizer;

import lombok.NonNull;
import org.springframework.context.ApplicationContextException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class TransactionAuthorizerService {

    private final Queue<Instant> requestTimes = new ConcurrentLinkedDeque<>();
    private static final int MAX_REQUESTS = 3;
    private static final long INTERVALO_SEGUNDOS = 120;

    private final Response response = new Response();

    public Response authorization(Request body){
        try{
            validaQtdRequest(response);
            validaContaAtiva(body, response);
            validaPrimeiraTransacao(body, response);
            validaSaldo(body, response);
            validaTransacaoSimilar(body, response);
            response.accountStatus = estadoAtualConta(body);
            return response;
        }catch (ApplicationContextException e){
            response.accountStatus = body.accountStatus;
            return response;
        }
    }

    private Response validaQtdRequest(Response response) throws ApplicationContextException {
        Instant now = Instant.now();
        //remove requisições mais antigas
        while(!requestTimes.isEmpty() &&
                requestTimes.peek().isBefore(now.minusSeconds(INTERVALO_SEGUNDOS))){
            requestTimes.poll();
        }

        //verifica se já atingiu o limite
        if(requestTimes.size() >= MAX_REQUESTS){
            response.violations.add(Violations.FREQUENCY_SMALL_INTERVAL.toString());
            throw new ApplicationContextException(Violations.FREQUENCY_SMALL_INTERVAL.toString());
        }
        requestTimes.add(now);
        return response;
    }

    private void validaContaAtiva(Request body, Response response) throws ApplicationContextException {
        if(body.accountStatus.active.toString().equals(Active.ACCOUNT_NOT_ACTIVE.toString())) {
            response.violations.add(Active.ACCOUNT_NOT_ACTIVE.toString());
            throw new ApplicationContextException(Active.ACCOUNT_NOT_ACTIVE.toString());
        }
    }

    private void validaPrimeiraTransacao(Request body, Response response) throws ApplicationContextException{
        //amount > 0.9*availableLimit
        if (body.accountStatus.history.isEmpty() && body.transaction.amount.compareTo(body.accountStatus.availableLimit.multiply(new BigDecimal("0.9"))) > 0) {
            response.violations.add(Violations.FIRST_TRANSACTION_ABOVE_THRESHOLD.toString());
            throw new ApplicationContextException(Violations.FIRST_TRANSACTION_ABOVE_THRESHOLD.toString());
        }
    }

    private void validaSaldo(Request body, Response response) throws ApplicationContextException{
        if(body.transaction.amount.compareTo(body.accountStatus.availableLimit) > 0) {
            response.violations.add(Violations.INSUFICIENT_LIMIT.toString());
            throw new ApplicationContextException(Violations.INSUFICIENT_LIMIT.toString());
        }
    }

    private void validaTransacaoSimilar(Request body, Response response) throws ApplicationContextException{
            Transaction lastTransaction = body.accountStatus.history.get(body.accountStatus.history.size() - 1);

            long difTime = ChronoUnit.MINUTES.between(body.transaction.time, lastTransaction.time);

            //não deve haver mais do que 1 transação similar (valor e comerciante) no intervalo de 2 minutos.
            if (difTime < 2 && lastTransaction.merchant.equals(body.transaction.merchant)  && lastTransaction.amount.equals(body.transaction.amount)){
                response.violations.add(Violations.DOUBLED_TRANSACTION.toString());
                throw new ApplicationContextException(Violations.DOUBLED_TRANSACTION.toString());
            }
    }

    private AccountStatus estadoAtualConta(Request body){
        AccountStatus estadoAtual = new AccountStatus();

        estadoAtual.active = Active.ACCOUNT_ACTIVE;
        estadoAtual.availableLimit = body.accountStatus.availableLimit.subtract(body.transaction.amount);
        estadoAtual.history.add(body.transaction);

        return estadoAtual;
    }

}
