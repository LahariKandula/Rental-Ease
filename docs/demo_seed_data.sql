-- RentEase demo data for local MySQL testing.
-- Run docs/schema.sql first, then run this file.
-- Demo logins:
--   owner:  laharikandual1104@gmail.com / lallu
--   tenant: laharirajyalakshmi@gmail.com / lahari
--   admin:  123456667@gmail.com / 12345667

USE auth_db;
DELETE FROM users
WHERE email IN (
  'laharikandual1104@gmail.com',
  'laharirajyalakshmi@gmail.com',
  '123456667@gmail.com'
);

INSERT INTO users (id, name, email, password, role, password_reset_code, password_reset_expires_at) VALUES
  (9101, 'Lahari Kandula', 'laharikandual1104@gmail.com',
   '$2a$10$LY4Hcta4gc.ka2614zlpfOtwylQ97IeKoYNEg9JXKICfuxOcKDLhS', 'OWNER', NULL, NULL),
  (9102, 'Lahari Rajyalakshmi', 'laharirajyalakshmi@gmail.com',
   '$2a$10$WzTxVwzR2aNhO6Fv4.mQHeXlASIqg8q1xJIKE/qN2qxvOYk/YijKq', 'TENANT', NULL, NULL),
  (9103, 'RentEase Admin', '123456667@gmail.com',
   '$2a$10$v7v7bLPToVJho/5YeLm1eutcIKYhSkW8jx4EEp9Qd8fAZvvkMf4Z.', 'ADMIN', NULL, NULL);

USE user_db;
DELETE FROM user_profiles
WHERE email IN (
  'laharikandual1104@gmail.com',
  'laharirajyalakshmi@gmail.com',
  '123456667@gmail.com'
);

INSERT INTO user_profiles (id, name, email, role) VALUES
  (9101, 'Lahari Kandula', 'laharikandual1104@gmail.com', 'OWNER'),
  (9102, 'Lahari Rajyalakshmi', 'laharirajyalakshmi@gmail.com', 'TENANT'),
  (9103, 'RentEase Admin', '123456667@gmail.com', 'ADMIN');

USE payment_db;
DELETE FROM payments WHERE booking_id BETWEEN 9201 AND 9212;

USE booking_db;
DELETE FROM bookings WHERE id BETWEEN 9201 AND 9212 OR user_id = 9102 OR owner_id = 9101;

USE property_db;
DELETE FROM properties WHERE id BETWEEN 9151 AND 9350 OR owner_id = 9101;

INSERT INTO properties
  (id, title, location, price, image_url, owner_id, booked, current_booking_id, booked_by_user_id)
WITH RECURSIVE property_numbers AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM property_numbers WHERE n < 200
)
SELECT
  9150 + n,
  CONCAT(
    CASE ((n - 1) % 10)
      WHEN 0 THEN 'Hyderabad Family Apartment '
      WHEN 1 THEN 'Chennai Sea Breeze Studio '
      WHEN 2 THEN 'Bengaluru Workstay Loft '
      WHEN 3 THEN 'Pune Garden Duplex '
      WHEN 4 THEN 'Mumbai Compact Apartment '
      WHEN 5 THEN 'Kochi Furnished Homestay '
      WHEN 6 THEN 'Vizag Beachside Flat '
      WHEN 7 THEN 'Delhi Metro Stay '
      WHEN 8 THEN 'Noida Smart Home '
      ELSE 'Coimbatore Green Villa '
    END,
    n
  ),
  CASE ((n - 1) % 10)
    WHEN 0 THEN 'Hyderabad, Gachibowli'
    WHEN 1 THEN 'Chennai, Besant Nagar'
    WHEN 2 THEN 'Bengaluru, Indiranagar'
    WHEN 3 THEN 'Pune, Baner'
    WHEN 4 THEN 'Mumbai, Andheri West'
    WHEN 5 THEN 'Kochi, Kakkanad'
    WHEN 6 THEN 'Visakhapatnam, Rushikonda'
    WHEN 7 THEN 'Delhi, Saket'
    WHEN 8 THEN 'Noida, Sector 62'
    ELSE 'Coimbatore, RS Puram'
  END,
  12000.00 + (n * 350.00),
  CASE ((n - 1) % 6)
    WHEN 0 THEN 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c'
    WHEN 1 THEN 'https://images.unsplash.com/photo-1600607687939-ce8a6c25118c'
    WHEN 2 THEN 'https://images.unsplash.com/photo-1600566753190-17f0baa2a6c3'
    WHEN 3 THEN 'https://images.unsplash.com/photo-1600210492486-724fe5c67fb0'
    WHEN 4 THEN 'https://images.unsplash.com/photo-1600607687644-c7171b42498f'
    ELSE 'https://images.unsplash.com/photo-1600047509807-ba8f99d2cdde'
  END,
  9101,
  CASE WHEN n IN (1, 3, 4, 7, 9, 10, 11) THEN TRUE ELSE FALSE END,
  CASE WHEN n IN (1, 3, 4, 7, 9, 10, 11) THEN 9200 + n ELSE NULL END,
  CASE WHEN n IN (1, 3, 4, 7, 9, 10, 11) THEN 9102 ELSE NULL END
FROM property_numbers;

USE booking_db;
INSERT INTO bookings
  (id, user_id, owner_id, property_id, property_title, date, start_date, end_date,
   duration_months, monthly_rent, total_amount, status)
VALUES
  (9201, 9102, 9101, 9151, 'Hyderabad Family Apartment 1', '2026-05-10', '2026-05-10', '2026-06-09', 1, 12350.00, 12350.00, 'CONFIRMED'),
  (9202, 9102, 9101, 9152, 'Chennai Sea Breeze Studio 2', '2026-05-12', '2026-05-12', '2026-07-11', 2, 12700.00, 25400.00, 'PENDING'),
  (9203, 9102, 9101, 9153, 'Bengaluru Workstay Loft 3', '2026-05-15', '2026-05-15', '2026-11-14', 6, 13050.00, 78300.00, 'CONFIRMED'),
  (9204, 9102, 9101, 9154, 'Pune Garden Duplex 4', '2026-05-18', '2026-05-18', '2027-05-17', 12, 13400.00, 160800.00, 'CONFIRMED'),
  (9205, 9102, 9101, 9155, 'Mumbai Compact Apartment 5', '2026-05-20', '2026-05-20', '2027-10-19', 17, 13750.00, 233750.00, 'PENDING'),
  (9206, 9102, 9101, 9156, 'Kochi Furnished Homestay 6', '2026-05-24', '2026-05-24', '2026-08-23', 3, 14100.00, 42300.00, 'CANCELLED'),
  (9207, 9102, 9101, 9157, 'Vizag Beachside Flat 7', '2026-06-01', '2026-06-01', '2026-07-31', 2, 14450.00, 28900.00, 'CONFIRMED'),
  (9208, 9102, 9101, 9158, 'Delhi Metro Stay 8', '2026-06-05', '2026-06-05', '2026-12-04', 6, 14800.00, 88800.00, 'PENDING'),
  (9209, 9102, 9101, 9159, 'Noida Smart Home 9', '2026-06-10', '2026-06-10', '2027-06-09', 12, 15150.00, 181800.00, 'CONFIRMED'),
  (9210, 9102, 9101, 9160, 'Coimbatore Green Villa 10', '2026-06-15', '2026-06-15', '2027-11-14', 17, 15500.00, 263500.00, 'COMPLETED'),
  (9211, 9102, 9101, 9161, 'Hyderabad Family Apartment 11', '2026-06-20', '2026-06-20', '2026-07-19', 1, 15850.00, 15850.00, 'CONFIRMED'),
  (9212, 9102, 9101, 9162, 'Chennai Sea Breeze Studio 12', '2026-06-25', '2026-06-25', '2026-08-24', 2, 16200.00, 32400.00, 'PENDING');

USE payment_db;
INSERT INTO payments
  (id, user_id, owner_id, payer_email, booking_id, property_id, property_title, amount, currency,
   gateway_provider, payment_method, status, transaction_id, provider_reference, checkout_url,
   client_secret, next_payment_due_at, due_reminder_sent, created_at, updated_at)
VALUES
  (9301, 9102, 9101, 'laharirajyalakshmi@gmail.com', 9201, 9151, 'Hyderabad Family Apartment 1',
   12350.00, 'INR', 'SIMULATION', 'UPI', 'SUCCESS', 'REN-DEMO-9301', 'UPI-DEMO-9301',
   NULL, NULL, '2026-06-10 10:00:00', FALSE, '2026-05-10 09:00:00', '2026-05-10 09:05:00'),
  (9302, 9102, 9101, 'laharirajyalakshmi@gmail.com', 9203, 9153, 'Bengaluru Workstay Loft 3',
   78300.00, 'INR', 'SIMULATION', 'EMI', 'PROCESSING', 'REN-DEMO-9302', 'EMI-DEMO-9302',
   NULL, NULL, NULL, FALSE, '2026-05-15 09:00:00', '2026-05-15 09:10:00'),
  (9303, 9102, 9101, 'laharirajyalakshmi@gmail.com', 9204, 9154, 'Pune Garden Duplex 4',
   160800.00, 'INR', 'SIMULATION', 'CARD', 'SUCCESS', 'REN-DEMO-9303', 'CARD-DEMO-9303',
   NULL, NULL, '2026-06-18 10:00:00', FALSE, '2026-05-18 09:00:00', '2026-05-18 09:05:00'),
  (9304, 9102, 9101, 'laharirajyalakshmi@gmail.com', 9207, 9157, 'Vizag Beachside Flat 7',
   28900.00, 'INR', 'SIMULATION', 'PAYMENT_GATEWAY', 'INITIATED', 'REN-DEMO-9304', NULL,
   NULL, NULL, NULL, FALSE, '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
  (9305, 9102, 9101, 'laharirajyalakshmi@gmail.com', 9209, 9159, 'Noida Smart Home 9',
   181800.00, 'INR', 'SIMULATION', 'BANK_TRANSFER', 'FAILED', 'REN-DEMO-9305', 'BANK-DEMO-9305',
   NULL, NULL, NULL, FALSE, '2026-06-10 09:00:00', '2026-06-10 09:20:00');

USE notification_db;
DELETE FROM notifications
WHERE recipient IN (
  'laharikandual1104@gmail.com',
  'laharirajyalakshmi@gmail.com',
  '123456667@gmail.com'
);

INSERT INTO notifications (id, type, recipient, message, created_at) VALUES
  (9401, 'SIGNUP_WELCOME', 'laharikandual1104@gmail.com',
   'Welcome to RentEase, Lahari Kandula. Your OWNER account is ready.', '2026-05-07 09:00:00'),
  (9402, 'SIGNUP_WELCOME', 'laharirajyalakshmi@gmail.com',
   'Welcome to RentEase, Lahari Rajyalakshmi. Your TENANT account is ready.', '2026-05-07 09:02:00'),
  (9403, 'PROPERTY_CREATED', 'laharikandual1104@gmail.com',
   '200 owner demo properties were added successfully, including 193 open rentals.', '2026-05-07 09:10:00'),
  (9404, 'BOOKING_CREATED', 'laharirajyalakshmi@gmail.com',
   'Your booking request for Hyderabad Family Apartment 1 was sent for owner review.', '2026-05-07 09:15:00'),
  (9405, 'BOOKING_RECEIVED', 'laharikandual1104@gmail.com',
   'New tenant booking requests are waiting for your acceptance.', '2026-05-07 09:15:00'),
  (9406, 'BOOKING_STATUS_CHANGED', 'laharirajyalakshmi@gmail.com',
   'Owner accepted Hyderabad Family Apartment 1. Payment options are now available.', '2026-05-07 09:30:00'),
  (9407, 'PAYMENT_SUCCESS', 'laharirajyalakshmi@gmail.com',
   'Payment for Hyderabad Family Apartment 1 is marked SUCCESS using UPI.', '2026-05-10 09:05:00');
