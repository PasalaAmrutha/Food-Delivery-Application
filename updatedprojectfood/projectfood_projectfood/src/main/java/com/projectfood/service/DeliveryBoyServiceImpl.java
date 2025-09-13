package com.projectfood.service;

import com.projectfood.entity.DeliveryBoy;
import com.projectfood.repository.DeliveryBoyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryBoyServiceImpl implements DeliveryBoyService {

    @Autowired
    private DeliveryBoyRepository repo;

    @Override
    public DeliveryBoy save(DeliveryBoy deliveryBoy) {
        return repo.save(deliveryBoy);
    }

    @Override
    public List<DeliveryBoy> findAll() {
        return repo.findAll();
    }

    @Override
    public List<DeliveryBoy> findAvailable() {
        return repo.findByAvailability(true);
    }
}
