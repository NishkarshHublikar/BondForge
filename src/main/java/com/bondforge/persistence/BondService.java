package com.bondforge.persistence;

import com.bondforge.model.BondTerms;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BondService {

    private final BondRepository repository;

    public BondService(BondRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BondTerms createBond(BondTerms terms) {
        if (repository.existsById(terms.bondId())) {
            throw new DuplicateKeyException(
                    "Bond already exists: " + terms.bondId()
            );
        }

        BondEntity saved = repository.saveAndFlush(new BondEntity(terms));
        return saved.toBondTerms();
    }

    @Transactional(readOnly = true)
    public BondTerms getBond(String bondId) {
        return repository.findById(bondId)
                .map(BondEntity::toBondTerms)
                .orElseThrow(() -> new BondNotFoundException(bondId));
    }

    @Transactional(readOnly = true)
    public List<BondTerms> getAllBonds() {
        return repository.findAll()
                .stream()
                .map(BondEntity::toBondTerms)
                .toList();
    }
}