package com.nequi.miapi.franchise;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByBranch_Franchise_IdOrderByBranch_IdAscStockDescIdAsc(Long franchiseId);

}
