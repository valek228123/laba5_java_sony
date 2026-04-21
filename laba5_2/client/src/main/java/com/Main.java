package com;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.server.enums.Operation;
import com.server.model.entities.Booking;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    public static void main(String[] args) {
        ServerClient client;
        try {
            client = ServerClient.getInstance();
        } catch (Exception e) {
            System.out.println("Не удалось подключиться к серверу: " + e.getMessage());
            return;
        }

        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> createBooking(client, sc);
                    case "2" -> updateBooking(client, sc);
                    case "3" -> deleteBooking(client, sc);
                    case "4" -> getUserBookings(client, sc);
                    case "5" -> getAllBookings(client);
                    case "0" -> {
                        Response resp = client.sendRequest(new Request(Operation.DISCONNECT, null));
                        printResponse(resp);
                        client.disconnect();
                        running = false;
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("=== Культурный центр: бронирования ===");
        System.out.println("1) CREATE_BOOKING");
        System.out.println("2) UPDATE_BOOKING");
        System.out.println("3) DELETE_BOOKING");
        System.out.println("4) GET_USER_BOOKINGS");
        System.out.println("5) GET_ALL_BOOKINGS");
        System.out.println("0) DISCONNECT / exit");
        System.out.print("Выбор: ");
    }

    private static void createBooking(ServerClient client, Scanner sc) {
        Booking booking = new Booking();
        System.out.print("Наименование мероприятия: ");
        booking.setEventTitle(sc.nextLine().trim());
        System.out.print("Дата (например 2026-04-07): ");
        booking.setDate(sc.nextLine().trim());
        System.out.print("Время (например 18:30): ");
        booking.setTime(sc.nextLine().trim());
        System.out.print("Фамилия бронирующего: ");
        booking.setUserLastName(sc.nextLine().trim());
        System.out.print("Культурный центр (название): ");
        booking.setCulturalCenterName(sc.nextLine().trim());

        String data = GSON.toJson(booking);
        Response resp = client.sendRequest(new Request(Operation.CREATE_BOOKING, data));
        printResponse(resp);
    }

    private static void updateBooking(ServerClient client, Scanner sc) {
        Booking booking = new Booking();
        System.out.print("ID брони для обновления: ");
        booking.setId(parseLongOrNull(sc.nextLine().trim()));

        System.out.println("Оставь поле пустым, чтобы не менять.");
        System.out.print("Новое наименование мероприятия: ");
        String eventTitle = sc.nextLine();
        if (!eventTitle.isBlank()) booking.setEventTitle(eventTitle.trim());

        System.out.print("Новая дата (например 2026-04-07): ");
        String date = sc.nextLine();
        if (!date.isBlank()) booking.setDate(date.trim());

        System.out.print("Новое время (например 18:30): ");
        String time = sc.nextLine();
        if (!time.isBlank()) booking.setTime(time.trim());

        System.out.print("Новая фамилия бронирующего: ");
        String lastName = sc.nextLine();
        if (!lastName.isBlank()) booking.setUserLastName(lastName.trim());

        System.out.print("Новый культурный центр (название): ");
        String centerName = sc.nextLine();
        if (!centerName.isBlank()) booking.setCulturalCenterName(centerName.trim());

        String data = GSON.toJson(booking);
        Response resp = client.sendRequest(new Request(Operation.UPDATE_BOOKING, data));
        printResponse(resp);
    }

    private static void deleteBooking(ServerClient client, Scanner sc) {
        System.out.print("ID брони для удаления: ");
        long id = Long.parseLong(sc.nextLine().trim());
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", id);

        Response resp = client.sendRequest(new Request(Operation.DELETE_BOOKING, GSON.toJson(payload)));
        printResponse(resp);
    }

    private static void getUserBookings(ServerClient client, Scanner sc) {
        System.out.print("Фамилия пользователя: ");
        String lastName = sc.nextLine().trim();
        Map<String, Object> payload = new HashMap<>();
        payload.put("lastName", lastName);

        Response resp = client.sendRequest(new Request(Operation.GET_USER_BOOKINGS, GSON.toJson(payload)));
        printResponse(resp);
    }

    private static void getAllBookings(ServerClient client) {
        Response resp = client.sendRequest(new Request(Operation.GET_ALL_BOOKINGS, null));
        printResponse(resp);
    }

    private static Long parseLongOrNull(String s) {
        if (s == null || s.isBlank()) return null;
        return Long.parseLong(s);
    }

    private static void printResponse(Response response) {
        if (response == null) {
            System.out.println("Response = null");
            return;
        }
        System.out.println("success = " + response.isSuccess());
        System.out.println("message = " + response.getMessage());
        if (response.getData() != null) {
            System.out.println("data = " + response.getData());
        }
    }
}
