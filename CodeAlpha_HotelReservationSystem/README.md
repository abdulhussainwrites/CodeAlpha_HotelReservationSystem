# CodeAlpha_HotelReservationSystem

A **hotel reservation system** written in Java, with a console version and a Swing GUI.
Built as **Task 4** of the CodeAlpha Java Programming Internship.

![Book a room](screenshots/book-a-room.png)
![Booking form](screenshots/booking-form.png)

## Features
- **Search** available rooms by dates, number of guests and room type
- **Room categories:** Standard, Deluxe and Suite, each with its own price, capacity and features (18 rooms)
- **Book** a room: guest details are validated and the booking gets an ID like `BK1001`
- **Payment simulation:** card (checked with the Luhn rule, expiry and CVV), UPI, or pay at hotel. No real money is used
- **Booking details** (receipt): price breakdown, tax, payment status and reference
- **Cancel** a booking with a refund policy: 100% up to 2 days before check-in, 50% one day before, none on the day
- **Double-booking protection:** a room can never be booked twice for overlapping dates
- **Manage bookings:** find by booking ID or phone number, plus an admin list of all bookings
- **Room status** for any night, with occupancy percentage
- **File storage:** everything is saved to `hotel_data.txt`, so bookings and availability survive restarts
- Console version and a Swing GUI with tabs and coloured statuses

![Receipt](screenshots/receipt.png)
![All bookings](screenshots/all-bookings.png)

## Business rules
| Rule | Value |
|---|---|
| Room prices per night | Standard Rs. 2,500, Deluxe Rs. 4,500, Suite Rs. 8,500 |
| Capacity | Standard 2, Deluxe 3, Suite 4 guests |
| Tax | 12% added to the room price |
| Longest stay | 30 nights |
| Bookings open | up to 365 days in advance |
| Check-in / check-out | 12:00 / 11:00 |

Prices, capacities and the currency symbol can be changed in `RoomCategory.java` and `Format.java`.

## Safety note on payments
This is a simulation. Card numbers and CVVs are **never saved**: after payment only a masked text such as
"Card ending 4242" and a reference number are stored. Demo card for testing: `4242 4242 4242 4242`, any future expiry, any 3-digit CVV.

## Concepts Used
- Object-Oriented Programming: classes, encapsulation, enums, custom exceptions, separation of logic from the user interface
- Collections: `ArrayList`
- Date handling with `java.time` (`LocalDate`, `ChronoUnit`) and an overlap check for availability
- File I/O with `java.nio.file`
- Exception handling (`BookingException`)
- Input validation with regular expressions
- Java Swing (`JTabbedPane`, `JTable`, `JSpinner`, dialogs)

## Project Structure
```
CodeAlpha_HotelReservationSystem/
├── src/
│   ├── HotelReservationSystem.java  # console version
│   ├── HotelGUI.java                # Swing GUI version
│   ├── Hotel.java                   # rooms, availability, booking, cancellation, refunds
│   ├── Reservation.java             # one booking and its receipt text
│   ├── Room.java / RoomCategory.java
│   ├── Guest.java
│   ├── Payment.java / PaymentRequest.java / PaymentMethod.java / PaymentProcessor.java
│   ├── HotelStorage.java            # save/load hotel_data.txt
│   ├── Validator.java               # names, phones, emails, dates
│   ├── Format.java                  # money and date formatting
│   └── BookingException.java
├── screenshots/
├── .gitignore
└── README.md
```

## How to Run
Requires JDK 8 or higher.

```bash
cd src
javac *.java

# Console version
java HotelReservationSystem

# GUI version
java HotelGUI
```
On the first run you can load a few demo bookings. Both versions share the same `hotel_data.txt`;
delete that file to start fresh.

## Author
Abdulhussain (abdulhussainwrites) - CodeAlpha Java Programming Intern
