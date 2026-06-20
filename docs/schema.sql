CREATE DATABASE IF NOT EXISTS auth_db;
CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS property_db;
CREATE DATABASE IF NOT EXISTS booking_db;
CREATE DATABASE IF NOT EXISTS payment_db;
CREATE DATABASE IF NOT EXISTS notification_db;

USE auth_db;
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL,
  password_reset_code VARCHAR(255),
  password_reset_expires_at DATETIME,
  INDEX idx_auth_users_email (email),
  INDEX idx_auth_users_role (role)
);

USE user_db;
CREATE TABLE IF NOT EXISTS user_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  role VARCHAR(30) NOT NULL,
  INDEX idx_user_profiles_email (email),
  INDEX idx_user_profiles_role (role)
);

USE property_db;
CREATE TABLE IF NOT EXISTS properties (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(180) NOT NULL,
  location VARCHAR(220) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  image_url TEXT,
  owner_id BIGINT NOT NULL,
  booked BOOLEAN NOT NULL DEFAULT FALSE,
  current_booking_id BIGINT,
  booked_by_user_id BIGINT,
  INDEX idx_properties_owner (owner_id),
  INDEX idx_properties_location (location),
  INDEX idx_properties_booked_price (booked, price)
);

USE booking_db;
CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  owner_id BIGINT NOT NULL,
  property_id BIGINT NOT NULL,
  property_title VARCHAR(180) NOT NULL,
  date DATE NOT NULL,
  start_date DATE,
  end_date DATE,
  duration_months INT,
  monthly_rent DECIMAL(12,2),
  total_amount DECIMAL(12,2),
  status VARCHAR(30) NOT NULL,
  INDEX idx_bookings_user (user_id),
  INDEX idx_bookings_owner (owner_id),
  INDEX idx_bookings_property_status (property_id, status),
  INDEX idx_bookings_property_dates (property_id, start_date, end_date)
);

USE payment_db;
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  owner_id BIGINT,
  payer_email VARCHAR(180),
  booking_id BIGINT NOT NULL,
  property_id BIGINT,
  property_title VARCHAR(180),
  amount DECIMAL(12,2) NOT NULL,
  currency VARCHAR(10) NOT NULL,
  gateway_provider VARCHAR(40) NOT NULL,
  payment_method VARCHAR(40) NOT NULL,
  status VARCHAR(30) NOT NULL,
  transaction_id VARCHAR(80) NOT NULL UNIQUE,
  provider_reference VARCHAR(120),
  checkout_url TEXT,
  client_secret VARCHAR(255),
  next_payment_due_at DATETIME,
  due_reminder_sent BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME,
  updated_at DATETIME,
  INDEX idx_payments_user (user_id),
  INDEX idx_payments_owner (owner_id),
  INDEX idx_payments_booking_status (booking_id, status),
  INDEX idx_payments_due (status, next_payment_due_at)
);

USE notification_db;
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  type VARCHAR(80) NOT NULL,
  recipient VARCHAR(180) NOT NULL,
  message TEXT NOT NULL,
  created_at DATETIME,
  INDEX idx_notifications_recipient (recipient),
  INDEX idx_notifications_type_created (type, created_at)
);
