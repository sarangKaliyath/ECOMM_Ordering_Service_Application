package com.ecomm.ecomm_ordering_service_application.respository;

import com.ecomm.ecomm_ordering_service_application.model.OrderHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderHistoryRepo extends JpaRepository<OrderHistory, Long> {
}
