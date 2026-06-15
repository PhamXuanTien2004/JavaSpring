package com.example.inventoryservice.repository;

import com.example.inventoryservice.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String>, JpaSpecificationExecutor<Inventory> {

    List<Inventory> findByProductIdIn(List<String> productIds);


//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("select p from inventory p where p.id in :ids") // select * form products where id in (:ids) for update
//    List<Inventory> findByIdInForUpdate(@Param("ids") List<String> ids);
}
