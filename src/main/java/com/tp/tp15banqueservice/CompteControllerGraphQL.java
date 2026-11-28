package com.tp.tp15banqueservice;

import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private CompteRepository compteRepository;
    private TransactionRepository transactionRepository;

    @QueryMapping
    public List<Compte> allComptes(){
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id){
        Compte compte = compteRepository.findById(id).orElse(null);
        if(compte == null) throw new RuntimeException(String.format("Compte %s not found", id));
        else return compte;
    }

    @MutationMapping
    public Compte saveCompte(@Argument Compte compte){
        return compteRepository.save(compte);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes()
                + transactionRepository.sumByType(TypeTransaction.DEPOT)
                - transactionRepository.sumByType(TypeTransaction.RETRAIT);
        double average = count > 0 ? sum / count : 0;

        return Map.of(
                "count", count,
                "sum", sum,
                "average", average
        );
    }

    @SchemaMapping(typeName = "Compte", field = "solde")
    public double compteSolde(Compte compte) {
        return compte.getSolde()
                + transactionRepository.sumByCompteAndType(compte, TypeTransaction.DEPOT)
                - transactionRepository.sumByCompteAndType(compte, TypeTransaction.RETRAIT);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format("Compte %s not found", id)));
        return transactionRepository.findByCompte(compte);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        return Map.of(
                "count", transactionRepository.count(),
                "sumDepots", transactionRepository.sumByType(TypeTransaction.DEPOT),
                "sumRetraits", transactionRepository.sumByType(TypeTransaction.RETRAIT)
        );
    }

    @MutationMapping
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transactionRequest) {
        Compte compte = compteRepository.findById(transactionRequest.getCompteId())
                .orElseThrow(() -> new RuntimeException(
                        String.format("Compte %s not found", transactionRequest.getCompteId())));
        if (transactionRequest.getMontant() <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }

        Transaction transaction = new Transaction();
        transaction.setMontant(transactionRequest.getMontant());
        String date = transactionRequest.getDate();
        transaction.setDate(date.contains("/")
                ? LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                : LocalDate.parse(date));
        transaction.setType(transactionRequest.getType());
        transaction.setCompte(compte);
        return transactionRepository.save(transaction);
    }
}