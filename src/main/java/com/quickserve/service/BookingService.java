package com.quickserve.service;

import com.quickserve.dto.BookingDto;
import java.util.List;

public interface BookingService {
    BookingDto createBooking(BookingDto bookingDto);
    List<BookingDto> getBookingsByCustomer(Long customerId);
    List<BookingDto> getBookingsByProvider(Long providerId);
    List<BookingDto> getAvailableBookings();
    BookingDto updateBookingStatus(Long id, String status, Long providerId);
    BookingDto submitReview(Long id, Integer rating, String comment);
    List<BookingDto> getAllBookings();
}
