package com.tp.tp15banqueservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class Tp15BanqueServiceApplicationTests {

    @Autowired
    private CompteControllerGraphQL compteController;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void transactionsUpdateCalculatedAccountBalanceAndStats() {
        Compte compte = new Compte();
        compte.setSolde(1000);
        compte.setDateCreation(LocalDate.of(2026, 11, 28));
        compte.setType(TypeCompte.COURANT);
        compte = compteRepository.save(compte);

        TransactionRequest depot = new TransactionRequest();
        depot.setCompteId(compte.getId());
        depot.setMontant(500);
        depot.setDate("2024/11/18");
        depot.setType(TypeTransaction.DEPOT);
        compteController.addTransaction(depot);

        TransactionRequest retrait = new TransactionRequest();
        retrait.setCompteId(compte.getId());
        retrait.setMontant(200);
        retrait.setDate("2024-11-19");
        retrait.setType(TypeTransaction.RETRAIT);
        compteController.addTransaction(retrait);

        assertEquals(1300, compteController.compteSolde(compte));
        assertEquals(2L, compteController.transactionStats().get("count"));
        assertEquals(500.0, compteController.transactionStats().get("sumDepots"));
        assertEquals(200.0, compteController.transactionStats().get("sumRetraits"));
        assertEquals(2, transactionRepository.findByCompte(compte).size());
    }
}
