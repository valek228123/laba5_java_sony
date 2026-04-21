package com.server.controllers;

import com.server.model.entities.Booking;
import com.server.network.Request;
import com.server.network.Response;
import com.server.services.BookingService;
import com.server.utils.Json;

import java.util.List;

public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public Response createBooking(Request request) {
        Booking booking = Json.GSON.fromJson(request.getData(), Booking.class);
        Booking created = bookingService.create(booking);
        return new Response(true, "Booking created", Json.GSON.toJson(created));
    }

    public Response updateBooking(Request request) {
        Booking booking = Json.GSON.fromJson(request.getData(), Booking.class);
        Booking updated = bookingService.update(booking);
        return new Response(true, "Booking updated", Json.GSON.toJson(updated));
    }

    private static final class DeletePayload {
        long id;
    }

    public Response deleteBooking(Request request) {
        DeletePayload payload = Json.GSON.fromJson(request.getData(), DeletePayload.class);
        bookingService.delete(payload.id);
        return new Response(true, "Booking deleted", null);
    }

    private static final class UserPayload {
        String lastName;
    }

    public Response getUserBookings(Request request) {
        UserPayload payload = Json.GSON.fromJson(request.getData(), UserPayload.class);
        List<Booking> list = bookingService.getByUserLastName(payload.lastName);
        return new Response(true, "User bookings", Json.GSON.toJson(list));
    }

    public Response getAllBookings() {
        List<Booking> list = bookingService.getAll();
        return new Response(true, "All bookings", Json.GSON.toJson(list));
    }
}
