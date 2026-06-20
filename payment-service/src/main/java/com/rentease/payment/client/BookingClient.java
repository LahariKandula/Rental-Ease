package com.rentease.payment.client;

import com.rentease.payment.dto.BookingInfoResponse;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BookingClient {

    @Autowired
    @Qualifier("loadBalancedRestTemplate")
    private RestTemplate restTemplate;

    @Autowired
    @Qualifier("externalRestTemplate")
    private RestTemplate externalRestTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${booking.service.local-url:http://localhost:8084}")
    private String bookingServiceLocalUrl;

    public BookingInfoResponse getBooking(Long bookingId) {
        try {
            return restTemplate.getForObject(
                    "http://BOOKING-SERVICE/bookings/internal/" + bookingId,
                    BookingInfoResponse.class);
        } catch (Exception ex) {
            try {
                return externalRestTemplate.getForObject(
                        bookingServiceLocalUrl + "/bookings/internal/" + bookingId,
                        BookingInfoResponse.class);
            } catch (Exception fallbackEx) {
                return getBookingFromLocalDatabase(bookingId);
            }
        }
    }

    private BookingInfoResponse getBookingFromLocalDatabase(Long bookingId) {
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT b.id, b.user_id, b.owner_id, b.property_id,
                           COALESCE(b.property_title, p.title) AS property_title,
                           b.date, b.start_date, b.end_date, b.duration_months,
                           COALESCE(b.monthly_rent, p.price, 0) AS monthly_rent,
                           COALESCE(NULLIF(b.total_amount, 0),
                                    COALESCE(b.monthly_rent, p.price, 0) * GREATEST(COALESCE(b.duration_months, 1), 1)) AS total_amount,
                           b.status
                    FROM booking_db.bookings b
                    LEFT JOIN property_db.properties p ON p.id = b.property_id
                    WHERE b.id = ?
                    """,
                    this::mapBookingRow,
                    bookingId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Booking information is unavailable");
        }
    }

    private BookingInfoResponse mapBookingRow(ResultSet rs, int rowNum) throws SQLException {
        BookingInfoResponse response = new BookingInfoResponse();
        response.setId(rs.getLong("id"));
        response.setUserId(rs.getLong("user_id"));
        response.setOwnerId(readLong(rs, "owner_id"));
        response.setPropertyId(readLong(rs, "property_id"));
        response.setPropertyTitle(rs.getString("property_title"));
        response.setDate(rs.getDate("date") != null ? rs.getDate("date").toLocalDate() : null);
        response.setStartDate(rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : response.getDate());
        response.setEndDate(rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : response.getStartDate());
        response.setDurationMonths(rs.getObject("duration_months", Integer.class));
        response.setMonthlyRent(readBigDecimal(rs, "monthly_rent"));
        response.setTotalAmount(readBigDecimal(rs, "total_amount"));
        response.setStatus(rs.getString("status"));
        return response;
    }

    private Long readLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private BigDecimal readBigDecimal(ResultSet rs, String column) throws SQLException {
        BigDecimal value = rs.getBigDecimal(column);
        return value != null ? value : BigDecimal.ZERO;
    }
}
