package com.janpakos.service;

import com.janpakos.model.Reservation;
import com.janpakos.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository repository;

    @Autowired
    public ReservationServiceImpl(ReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Reservation> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Reservation> findById(String id) {
        return repository.findById(id);
    }

    @Override
    public Reservation create(Reservation reservation) {
        reservation.setId(null); // let MongoDB generate the id
        return repository.save(reservation);
    }

    @Override
    public Optional<Reservation> update(String id, Map<String, Object> fields) {
        return repository.findById(id).map(existing -> {
            fields.forEach((key, value) -> {
                if (value == null) return;
                switch (key) {
                    case "checkInDate"  -> existing.setCheckInDate(parseDate(value.toString()));
                    case "checkOutDate" -> existing.setCheckOutDate(parseDate(value.toString()));
                    case "guestName"    -> existing.setGuestName(value.toString());
                    case "guestEmail"   -> existing.setGuestEmail(value.toString());
                    case "roomNumber"   -> existing.setRoomNumber(((Number) value).intValue());
                }
            });
            return repository.save(existing);
        });
    }

    @Override
    public boolean delete(String id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    // Handles both "2024-01-15" and Angular's "2024-01-15T00:00:00.000Z"
    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return Instant.parse(value).atZone(ZoneOffset.UTC).toLocalDate();
        }
    }
}
