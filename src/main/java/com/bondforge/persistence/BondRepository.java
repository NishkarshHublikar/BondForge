package com.bondforge.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BondRepository extends JpaRepository<BondEntity, String> {
}