package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.model.entities.Booking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class BookingService {
    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public Booking create(Booking booking) {
        if (booking == null) {
            throw new ResponseException("Booking is null");
        }
        if (booking.getEventTitle() == null || booking.getEventTitle().isBlank()) {
            throw new ResponseException("Event title is required");
        }
        if (booking.getDate() == null || booking.getDate().isBlank()) {
            throw new ResponseException("Date is required");
        }
        if (booking.getTime() == null || booking.getTime().isBlank()) {
            throw new ResponseException("Time is required");
        }
        if (booking.getUserLastName() == null || booking.getUserLastName().isBlank()) {
            throw new ResponseException("User last name is required");
        }

        long id = idSeq.getAndIncrement();
        Booking created = new Booking(
                id,
                booking.getEventTitle(),
                booking.getDate(),
                booking.getTime(),
                booking.getUserLastName(),
                booking.getCulturalCenterName()
        );
        bookings.put(id, created);
        return created;
    }

    public Booking update(Booking booking) {
        if (booking == null || booking.getId() == null) {
            throw new ResponseException("Booking id is required for update");
        }
        Booking existing = bookings.get(booking.getId());
        if (existing == null) {
            throw new ResponseException("Booking not found: id=" + booking.getId());
        }

        if (booking.getEventTitle() != null) existing.setEventTitle(booking.getEventTitle());
        if (booking.getDate() != null) existing.setDate(booking.getDate());
        if (booking.getTime() != null) existing.setTime(booking.getTime());
        if (booking.getUserLastName() != null) existing.setUserLastName(booking.getUserLastName());
        if (booking.getCulturalCenterName() != null) existing.setCulturalCenterName(booking.getCulturalCenterName());

        bookings.put(existing.getId(), existing);
        return existing;
    }

    public void delete(long id) {
        Booking removed = bookings.remove(id);
        if (removed == null) {
            throw new ResponseException("Booking not found: id=" + id);
        }
    }

    public List<Booking> getAll() {
        return bookings.values().stream()
                .sorted(Comparator.comparingLong(Booking::getId))
                .toList();
    }

    public List<Booking> getByUserLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            throw new ResponseException("Last name is required");
        }
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.values()) {
            if (b.getUserLastName() != null && b.getUserLastName().equalsIgnoreCase(lastName)) {
                result.add(b);
            }
        }
        result.sort(Comparator.comparingLong(Booking::getId));
        return result;
    }
}
