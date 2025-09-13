package com.projectfood.service;

import com.projectfood.entity.DeliveryBoy;
import java.util.List;

public interface DeliveryBoyService {
    DeliveryBoy save(DeliveryBoy deliveryBoy);
    List<DeliveryBoy> findAll();
    List<DeliveryBoy> findAvailable();
}
