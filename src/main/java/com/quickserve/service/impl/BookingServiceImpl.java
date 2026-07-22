package com.quickserve.service.impl;

import com.quickserve.dto.BookingDto;
import com.quickserve.entity.Booking;
import com.quickserve.entity.ServiceItem;
import com.quickserve.entity.User;
import com.quickserve.repository.BookingRepository;
import com.quickserve.repository.ServiceItemRepository;
import com.quickserve.repository.UserRepository;
import com.quickserve.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;

    public BookingServiceImpl(BookingRepository bookingRepository, UserRepository userRepository, ServiceItemRepository serviceItemRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public BookingDto createBooking(BookingDto dto) {
        User customer = userRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setBookingDate(dto.getBookingDate());
        booking.setBookingTime(dto.getBookingTime());
        booking.setAddress(dto.getAddress());
        booking.setStatus("PENDING");
        booking.setPaymentOption(dto.getPaymentOption() != null ? dto.getPaymentOption() : "CASH");
        booking.setNotes(dto.getNotes());

        if (dto.getServiceId() != null) {
            ServiceItem serviceItem = serviceItemRepository.findById(dto.getServiceId())
                    .orElseThrow(() -> new RuntimeException("Service not found"));
            booking.setServiceItem(serviceItem);
            booking.setTotalAmount(serviceItem.getBasePrice());
        } else if (dto.getProviderId() != null) {
            User provider = userRepository.findById(dto.getProviderId())
                    .orElseThrow(() -> new RuntimeException("Provider not found"));
            booking.setProvider(provider);
            // Default price for direct provider booking if not specified
            booking.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : new java.math.BigDecimal("50.00"));
        } else {
            throw new RuntimeException("Either Service ID or Provider ID must be provided");
        }

        Booking saved = bookingRepository.save(booking);
        return mapToDto(saved);
    }

    @Override
    public List<BookingDto> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDto> getBookingsByProvider(Long providerId) {
        return bookingRepository.findByProviderIdOrderByCreatedAtDesc(providerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDto> getAvailableBookings() {
        return bookingRepository.findByStatus("PENDING").stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BookingDto updateBookingStatus(Long bookingId, String status, Long providerId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        booking.setStatus(status);
        if (providerId != null) {
            User provider = userRepository.findById(providerId)
                    .orElseThrow(() -> new RuntimeException("Provider not found"));
            booking.setProvider(provider);
        }
        
        Booking updated = bookingRepository.save(booking);
        return mapToDto(updated);
    }

    private BookingDto mapToDto(Booking entity) {
        BookingDto dto = new BookingDto();
        dto.setId(entity.getId());
        dto.setCustomerId(entity.getCustomer().getId());
        dto.setCustomerName(entity.getCustomer().getFirstName() + " " + entity.getCustomer().getLastName());
        if (entity.getProvider() != null) {
            dto.setProviderId(entity.getProvider().getId());
            dto.setProviderName(entity.getProvider().getFirstName() + " " + entity.getProvider().getLastName());
        }
        if (entity.getServiceItem() != null) {
            dto.setServiceId(entity.getServiceItem().getId());
            dto.setServiceName(entity.getServiceItem().getName());
        }
        dto.setBookingDate(entity.getBookingDate());
        dto.setBookingTime(entity.getBookingTime());
        dto.setAddress(entity.getAddress());
        dto.setStatus(entity.getStatus());
        dto.setPaymentOption(entity.getPaymentOption());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setNotes(entity.getNotes());
        dto.setReviewRating(entity.getReviewRating());
        dto.setReviewComment(entity.getReviewComment());
        if (entity.getProvider() != null && "ACCEPTED".equals(entity.getStatus())) {
            dto.setProviderPhone(entity.getProvider().getPhone());
        }
        return dto;
    }
    @Override
    public BookingDto submitReview(Long id, Integer rating, String comment) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!"COMPLETED".equals(booking.getStatus())) {
            throw new RuntimeException("Can only review completed bookings");
        }
        if (booking.getReviewRating() != null) {
            throw new RuntimeException("Booking has already been reviewed");
        }

        booking.setReviewRating(rating);
        booking.setReviewComment(comment);
        bookingRepository.save(booking);

        // Update Provider rating
        if (booking.getProvider() != null) {
            User provider = booking.getProvider();
            int currentCount = provider.getReviewCount() == null ? 0 : provider.getReviewCount();
            double currentRating = provider.getRating() == null ? 5.0 : provider.getRating();

            // Calculate new average
            double newRating = ((currentRating * currentCount) + rating) / (currentCount + 1);
            
            provider.setReviewCount(currentCount + 1);
            provider.setRating(newRating);
            userRepository.save(provider);
        }

        return mapToDto(booking);
    }

    @Override
    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
}
