package com.demo.ecommercedemo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.ecommercedemo.entity.MerchantOrder;

@Repository
public interface MerchantOrderRepository extends JpaRepository<MerchantOrder, String> {

}
