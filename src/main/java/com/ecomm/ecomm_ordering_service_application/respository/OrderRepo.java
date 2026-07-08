package com.ecomm.ecomm_ordering_service_application.respository;

import com.ecomm.ecomm_ordering_service_application.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {
}
