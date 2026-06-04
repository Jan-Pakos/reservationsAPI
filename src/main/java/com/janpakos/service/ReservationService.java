package com.janpakos.service;

import com.janpakos.model.Reservation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ReservationService {
    List<Reservation> findAll();
    Optional<Reservation> findById(String id);
    Reservation create(Reservation reservation);
    Optional<Reservation> update(String id, Map<String, Object> fields);
    boolean delete(String id);
}
