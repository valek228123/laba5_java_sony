package com.server.network;

import com.server.controllers.BookingController;
import com.server.enums.Operation;
import com.server.exceptions.ResponseException;
import com.server.services.BookingService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientThread {
    private static final BookingService BOOKING_SERVICE = new BookingService();

    private final Socket clientSocket;
    private final BookingController bookingController;

    public ClientThread(Socket socket) {
        this.clientSocket = socket;
        this.bookingController = new BookingController(BOOKING_SERVICE);
    }

    public void run() {
        try (
                ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream());
                ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream())
        ) {
            boolean keepRunning = true;
            while (keepRunning) {
                try {
                    Request request = (Request) input.readObject();

                    if (request != null) {
                        Response response = processRequest(request);
                        if (request.getOperation() == Operation.DISCONNECT) {
                            keepRunning = false;
                        }
                        output.writeObject(response);
                        output.flush();
                    } else {
                        Response errorResponse = new Response(false, "Received invalid object", null);
                        output.writeObject(errorResponse);
                        output.flush();
                    }
                } catch (IOException e) {
                    System.err.println("Connection error: " + e.getMessage());
                    keepRunning = false;
                } catch (ClassNotFoundException e) {
                    System.err.println("Class not found: " + e.getMessage());
                    keepRunning = false;
                } catch (Exception e) {
                    e.printStackTrace();
                    keepRunning = false;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            closeConnection();
        }
    }

    private Response processRequest(Request request) {
        try {
            return switch (request.getOperation()) {
                case CREATE_BOOKING -> bookingController.createBooking(request);
                case UPDATE_BOOKING -> bookingController.updateBooking(request);
                case DELETE_BOOKING -> bookingController.deleteBooking(request);
                case GET_USER_BOOKINGS -> bookingController.getUserBookings(request);
                case GET_ALL_BOOKINGS -> bookingController.getAllBookings();
                case DISCONNECT -> new Response(true, "Disconnected successfully", null);
            };
        } catch (ResponseException e) {
            return new Response(false, e.getMessage(), null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Something went wrong on the server side!", null);
        }
    }

    private void closeConnection() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
