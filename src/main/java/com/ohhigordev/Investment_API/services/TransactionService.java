package com.ohhigordev.Investment_API.services;

import com.ohhigordev.Investment_API.domain.enums.TransactionType;
import com.ohhigordev.Investment_API.domain.exceptions.BusinessException;
import com.ohhigordev.Investment_API.domain.models.Transaction;
import com.ohhigordev.Investment_API.repositories.TransactionRepository;
import com.ohhigordev.Investment_API.web.dto.DashBoardDTO;
import com.ohhigordev.Investment_API.web.dto.TransactionRequest;
import com.ohhigordev.Investment_API.web.dto.WalletItemDTO;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // Cria um construtor para a injeção de dependências automáticas
public class TransactionService {

    private final TransactionRepository repository;

    public Transaction saveTransaction(TransactionRequest dto){

        // 1. Se for uma venda precisamos primeiro checar se o usuário tem saldo suficiente:
        if(dto.type() == TransactionType.SELL){
            validateStockBalance(dto.ticker(), dto.quantity());
        }

        // 2. Converter o DTO para entidade ( Manual por enquanto )
        Transaction entity = new Transaction();
        entity.setTicker(dto.ticker().toUpperCase());
        entity.setType(dto.type());
        entity.setQuantity(dto.quantity());
        entity.setPrice(dto.price());
        entity.setTransactionDate(dto.transactionDate());

        // 3. traduz o INSERT INTO no SQL:
        return repository.save(entity);

    }

    public List<WalletItemDTO> getWalletSummary(){
        List<Transaction> allTransactions = repository.findAll();

        // Agrupar as transações por ticket
        return allTransactions.stream()
                .collect(Collectors.groupingBy(Transaction::getTicker))
                .entrySet().stream()
                .map(entry -> calculeSummary(entry.getKey(), entry.getValue()))
                .toList();

    }
    @Transactional
    public Transaction updateTransaction(Long id, TransactionRequest dto){
        // Vamos começar lançando uma exception caso a transação não seja encontrada
        Transaction existingTransaction = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Transação não encontrada"));

        // Vamos validar se o Ticket mudou ou a Quantidade/Tipo mudou, precisamos validar
        validateUpdateImpact(existingTransaction, dto);

        // Atualizar os dados da entidade existente com os novos dados do DTO
        existingTransaction.setTicker(dto.ticker().toUpperCase());
        existingTransaction.setQuantity(dto.quantity());
        existingTransaction.setPrice(dto.price());
        existingTransaction.setType(dto.type());
        existingTransaction.setTransactionDate(dto.transactionDate());

        // Se a alteração for para uma VENDA ou mudar a quantidade,
        // validaremos o saldo aqui novamente

        return repository.save(existingTransaction);
    }

    public DashBoardDTO getDashboard(){
        List<WalletItemDTO> items = getWalletSummary();

        // 1. Soma quanto já foi investido (totalCost que já calculamos no summary)
        BigDecimal totalInvested = items.stream()
                .map(WalletItemDTO::totalInvested)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. Calcula o valor atual total baseado no preço do mercado
        BigDecimal currentTotalValue = items.stream()
                .map(item -> {
                    BigDecimal currentPrice = getMockCurrentPrice(item.ticker());
                    return currentPrice.multiply(new BigDecimal(item.totalQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Lucro/Prejuízo em reais
        BigDecimal totalPL = currentTotalValue.subtract(totalInvested);

        // 4. Rentabilidade em %
        Double profitability = 0.0;
        if (totalInvested.compareTo(BigDecimal.ZERO) > 0){
            profitability = totalPL.divide(totalInvested, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).doubleValue();
        }

        return new DashBoardDTO(totalInvested, currentTotalValue, totalPL, profitability, items);
    }


    public void deleteTransaction(Long id){
        // 1. Verificar se a transação existe antes de tentar deletar:
        Transaction transactionToDelete = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Transação não encontrada"));

        String ticker = transactionToDelete.getTicker();

        // 2. Calcular o saldo atual ativo
        List<Transaction> allTransaction = repository.findByTicker(ticker);

        int currentBalance = allTransaction.stream()
                .mapToInt(t -> t.getType() == TransactionType.BUY ? t.getQuantity() : -t.getQuantity())
                .sum();

        // 3. Verifica o impacto: se for deletar uma COMPRA, o saldo vai diminuir
        if(transactionToDelete.getType() == TransactionType.BUY){
            int balanceAfterDelete = currentBalance - transactionToDelete.getQuantity();

            if (balanceAfterDelete < 0){
                throw new BusinessException("Não é possível deletar essa compra pois o saldo de "
                + ticker + " ficaria negativo (" + balanceAfterDelete + " ). "
                + "Delete ou ajuste as vendas primeiro.");
            }

        }

        // 4. Se passou a validação ou se deleção de uma VENDA (que sempre aumenta o saldo), deleta
        repository.delete(transactionToDelete);

    }

    private WalletItemDTO calculeSummary(String ticker, List<Transaction> transactions) {
        int totalQty = 0;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (Transaction t : transactions){
            if (t.getType() == TransactionType.BUY){
                totalQty += t.getQuantity();

                // Custo total = quantidade * preço unitário
                totalCost = totalCost.add(t.getPrice().multiply(new BigDecimal(t.getQuantity())));
            }else {
                // Na venda o preço médio não muda, apenas a quantidade
                totalQty -= t.getQuantity();
            }
        }
        // Preço médio = Custo total / Quantidade total ( Evitando a divisão por zero).
        BigDecimal avgPrice = totalQty > 0
                ? totalCost.divide(new BigDecimal(totalQty), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new WalletItemDTO(ticker, totalQty, avgPrice, totalCost);
    }

    private void validateStockBalance(@NotBlank String ticker, @Positive Integer quantitytoSell) {
        // Buscar todas as transações desse papel
        List<Transaction> transactions = repository.findByTicker(ticker.toUpperCase());

        // Calcular o saldo atual: soma BUYS e subtrai SELLS
        int currentBalance = transactions.stream()
                .mapToInt(t -> t.getType() == TransactionType.BUY ? t.getQuantity() : -t.getQuantity())
                .sum();

        if(currentBalance < quantitytoSell){
            throw new BusinessException("Saldo insuficiente para o ativo: " + ticker +
                    ". Saldo atual: " + currentBalance);
        }
    }

    private void validateUpdateImpact(Transaction existingTransaction, TransactionRequest dto) {
        int currentBalanceOriginal = calculateBalance(existingTransaction.getTicker());

        // CASO 1: O Ticker continua o mesmo
        if (existingTransaction.getTicker().equalsIgnoreCase(dto.ticker())) {
            int impact = calculateImpact(existingTransaction, dto);
            if (currentBalanceOriginal + impact < 0) {
                throw new BusinessException("Alteração inválida: saldo de " + existingTransaction.getTicker() + " ficaria negativo!");
            }
        }
        // CASO 2: O usuário mudou o Ticker da transação
        else {
            // 1. Validar se remover a transação do Ticker ANTIGO quebra o saldo dele
            int impactOld = (existingTransaction.getType() == TransactionType.BUY) ?
                    -existingTransaction.getQuantity() : existingTransaction.getQuantity();

            if (currentBalanceOriginal + impactOld < 0) {
                throw new BusinessException("Não pode mudar o ticker: o saldo do antigo (" + existingTransaction.getTicker() + ") ficaria negativo.");
            }

            // 2. Validar se adicionar a nova transação no NOVO Ticker quebra o saldo dele
            int balanceNew = calculateBalance(dto.ticker());
            int impactOnNew = (dto.type() == TransactionType.BUY) ? dto.quantity() : -dto.quantity();

            if (balanceNew + impactOnNew < 0) {
                throw new BusinessException("Não pode mudar para o ticker " + dto.ticker() + ": saldo insuficiente no novo ativo.");
            }
        }
    }


    // Evita a repetição de código
    private int calculateBalance(String ticker) {
        return repository.findByTicker(ticker.toUpperCase()).stream()
                .mapToInt(t -> t.getType() == TransactionType.BUY ? t.getQuantity() : -t.getQuantity())
                .sum();
    }

    private int calculateImpact(Transaction old, TransactionRequest next){
        // Diferença entre o que era e o que vai ser:
        int oldVal = (old.getType() == TransactionType.BUY) ? old.getQuantity() : -old.getQuantity();
        int newVal = (next.type() == TransactionType.BUY ? next.quantity() : -next.quantity());
        return  newVal - oldVal;
    }

    private BigDecimal getMockCurrentPrice(String ticker){
        return switch (ticker.toUpperCase()){
            case "PETR4" -> new BigDecimal("40.00"); // Voê pagou 35.50, lucro!
            case "VALE3" -> new BigDecimal("38.00"); // Voê pagou 42.75, prejuízo!
            default -> new BigDecimal("50.00");
        };
    }

}
