-- Essential data for Hospital Management System with comprehensive doctor database

-- Roles
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ADMIN'), (2, 'DOCTOR'), (3, 'PATIENT');

-- Departments
INSERT IGNORE INTO departments (id, name, description) VALUES
(1, 'General Medicine', 'Basic healthcare and general illnesses'),
(2, 'Cardiology', 'Heart related treatments'),
(3, 'Neurology', 'Brain and nervous system'),
(4, 'Orthopedics', 'Bone and joint care'),
(5, 'Pediatrics', 'Child healthcare'),
(6, 'Dermatology', 'Skin treatments'),
(7, 'Gynecology', 'Women health'),
(8, 'ENT', 'Ear Nose Throat'),
(9, 'Ophthalmology', 'Eye care'),
(10, 'Psychiatry', 'Mental health');

-- Passwords are 'Password123'
INSERT IGNORE INTO users (id, full_name, email, password, phone, enabled) VALUES 
(1, 'System Admin', 'admin@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '1234567890', 1),
(2, 'Dr. Smith', 'smith@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '1234567891', 1),
(3, 'Dr. Jones', 'jones@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '1234567892', 1),
(4, 'John Doe', 'john@gmail.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '1234567893', 1),
(5, 'Jane Roe', 'jane@gmail.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '1234567894', 1),
(6, 'Dr. Rajesh Kumar', 'rajesh.kumar@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543210', 1),
(7, 'Dr. Sunil Rao', 'sunil.rao@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543211', 1),
(8, 'Dr. Kavya Sharma', 'kavya.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543212', 1),
(9, 'Dr. Amit Verma', 'amit.verma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543213', 1),
(10, 'Dr. Pooja Singh', 'pooja.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543214', 1),
(11, 'Dr. Ramesh Gupta', 'ramesh.gupta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543215', 1),
(12, 'Dr. Anjali Sharma', 'anjali.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543216', 1),
(13, 'Dr. Vivek Reddy', 'vivek.reddy@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543217', 1),
(14, 'Dr. Neeraj Singh', 'neeraj.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543218', 1),
(15, 'Dr. Sneha Kapoor', 'sneha.kapoor@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543219', 1),
(16, 'Dr. Rohit Mehta', 'rohit.mehta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543220', 1),
(17, 'Dr. Ayesha Khan', 'ayesha.khan@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543221', 1),
(18, 'Dr. Ravi Teja', 'ravi.teja@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543222', 1),
(19, 'Dr. Neha Gupta', 'neha.gupta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543223', 1),
(20, 'Dr. Sandeep Rao', 'sandeep.rao@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543224', 1),
(21, 'Dr. Priyanka Das', 'priyanka.das@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543225', 1),
(22, 'Dr. Vikram Singh', 'vikram.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543226', 1),
(23, 'Dr. Harsha Vardhan', 'harsha.vardhan@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543227', 1),
(24, 'Dr. Sneha Reddy', 'sneha.reddy@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543228', 1),
(25, 'Dr. Arvind Kumar', 'arvind.kumar@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543229', 1),
(26, 'Dr. Karthik Reddy', 'karthik.reddy@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543230', 1),
(27, 'Dr. Manoj Sharma', 'manoj.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543231', 1),
(28, 'Dr. Deepak Verma', 'deepak.verma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543232', 1),
(29, 'Dr. Nisha Patel', 'nisha.patel@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543233', 1),
(30, 'Dr. Priya Nair', 'priya.nair@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543234', 1),
(31, 'Dr. Kiran Das', 'kiran.das@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543235', 1),
(32, 'Dr. Meena Iyer', 'meena.iyer@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543236', 1),
(33, 'Dr. Ritu Sharma', 'ritu.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543237', 1),
(34, 'Dr. Arjun Kapoor', 'arjun.kapoor@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543238', 1),
(35, 'Dr. Sneha Verma', 'sneha.verma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543239', 1),
(36, 'Dr. Arjun Patel', 'arjun.patel@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543240', 1),
(37, 'Dr. Meera Shah', 'meera.shah@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543241', 1),
(38, 'Dr. Rakesh Jain', 'rakesh.jain@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543242', 1),
(39, 'Dr. Pooja Mehta', 'pooja.mehta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543243', 1),
(40, 'Dr. Nikhil Gupta', 'nikhil.gupta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543244', 1),
(41, 'Dr. Aarti Singh', 'aarti.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543245', 1),
(42, 'Dr. Kavitha Rao', 'kavitha.rao@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543246', 1),
(43, 'Dr. Shreya Iyer', 'shreya.iyer@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543247', 1),
(44, 'Dr. Poonam Verma', 'poonam.verma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543248', 1),
(45, 'Dr. Nisha Sharma', 'nisha.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543249', 1),
(46, 'Dr. Ritu Singh', 'ritu.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543250', 1),
(47, 'Dr. Ananya Gupta', 'ananya.gupta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543251', 1),
(48, 'Dr. Suresh Babu', 'suresh.babu@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543252', 1),
(49, 'Dr. Karthik Nair', 'karthik.nair@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543253', 1),
(50, 'Dr. Rohini Das', 'rohini.das@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543254', 1),
(51, 'Dr. Manish Gupta', 'manish.gupta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543255', 1),
(52, 'Dr. Sneha Joshi', 'sneha.joshi@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543256', 1),
(53, 'Dr. Rahul Verma', 'rahul.verma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543257', 1),
(54, 'Dr. Meena Iyer', 'meena.iyer2@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543258', 1),
(55, 'Dr. Ajay Kumar', 'ajay.kumar@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543259', 1),
(56, 'Dr. Pooja Nair', 'pooja.nair@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543260', 1),
(57, 'Dr. Nikhil Shah', 'nikhil.shah@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543261', 1),
(58, 'Dr. Ramesh Iyer', 'ramesh.iyer@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543262', 1),
(59, 'Dr. Kavya Patel', 'kavya.patel@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543263', 1),
(60, 'Dr. Vinay Kumar', 'vinay.kumar@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543264', 1),
(61, 'Dr. Neha Sharma', 'neha.sharma@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543265', 1),
(62, 'Dr. Rahul Mehta', 'rahul.mehta@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543266', 1),
(63, 'Dr. Priya Singh', 'priya.singh@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543267', 1),
(64, 'Dr. Amit Das', 'amit.das@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543268', 1),
(65, 'Dr. Kavya Reddy', 'kavya.reddy@hospital.com', '$2a$10$wN1k3.Z7e05GfN3K7E7v9.HwOIfb.2dFmYn.LgL1L5X37oM.lV1s.', '9876543269', 1);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES 
(1, 1), (2, 2), (3, 2), (4, 3), (5, 3),
(6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (11, 2), (12, 2), (13, 2), (14, 2), (15, 2), (16, 2), (17, 2),
(18, 2), (19, 2), (20, 2), (21, 2), (22, 2), (23, 2), (24, 2), (25, 2), (26, 2), (27, 2), (28, 2), (29, 2),
(30, 2), (31, 2), (32, 2), (33, 2), (34, 2), (35, 2), (36, 2), (37, 2), (38, 2), (39, 2), (40, 2), (41, 2),
(42, 2), (43, 2), (44, 2), (45, 2), (46, 2), (47, 2), (48, 2), (49, 2), (50, 2), (51, 2), (52, 2), (53, 2),
(54, 2), (55, 2), (56, 2), (57, 2), (58, 2), (59, 2), (60, 2), (61, 2), (62, 2), (63, 2), (64, 2), (65, 2);

INSERT IGNORE INTO doctors (id, user_id, department_id, specialization, qualification, experience, consultation_fee, available_days, available_time_start, available_time_end, bio, rating) VALUES 
-- ================= GENERAL MEDICINE (1) =================
(1, 6, 1, 'General Physician', 'MBBS, MD', 10, 500.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Experienced general physician with expertise in comprehensive healthcare.', 4.5),
(2, 7, 1, 'General Physician', 'MBBS', 7, 400.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Dedicated general practitioner focused on patient care.', 4.2),
(3, 8, 1, 'General Physician', 'MBBS', 5, 350.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Compassionate doctor committed to community health.', 4.1),
(4, 9, 1, 'General Physician', 'MBBS, MD', 9, 450.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'Specialized in preventive medicine and health education.', 4.3),
(5, 10, 1, 'General Physician', 'MBBS', 6, 400.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '15:00:00', 'Focused on holistic patient treatment and wellness.', 4.0),
(6, 11, 1, 'General Physician', 'MBBS, MD', 12, 550.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '08:00:00', '12:00:00', 'Senior physician with extensive experience in internal medicine.', 4.6),

-- ================= CARDIOLOGY (2) =================
(7, 12, 2, 'Cardiologist', 'MBBS, DM', 12, 800.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '15:00:00', 'Expert cardiologist specializing in heart diseases and interventions.', 4.8),
(8, 13, 2, 'Cardiologist', 'MBBS, MD', 9, 750.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '16:00:00', 'Specialist in cardiovascular medicine and echocardiography.', 4.6),
(9, 14, 2, 'Cardiologist', 'MBBS, DM', 11, 820.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Interventional cardiologist with advanced procedure expertise.', 4.7),
(10, 15, 2, 'Cardiologist', 'MBBS, MD', 8, 700.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '14:00:00', '18:00:00', 'Focused on preventive cardiology and patient education.', 4.4),
(11, 16, 2, 'Cardiologist', 'MBBS, DNB', 6, 680.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Cardiac electrophysiologist specializing in arrhythmias.', 4.3),
(12, 17, 2, 'Cardiologist', 'MBBS, DM', 10, 780.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '11:00:00', '15:00:00', 'Pediatric and adult cardiology specialist.', 4.5),

-- ================= NEUROLOGY (3) =================
(13, 18, 3, 'Neurologist', 'MBBS, MD', 8, 900.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '16:00:00', 'Neurology specialist with expertise in brain disorders.', 4.6),
(14, 19, 3, 'Neurologist', 'MBBS, DM', 6, 850.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '12:00:00', '17:00:00', 'Focused on neurological rehabilitation and therapy.', 4.4),
(15, 20, 3, 'Neurologist', 'MBBS, MD', 9, 880.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Epilepsy and movement disorder specialist.', 4.5),
(16, 21, 3, 'Neurologist', 'MBBS, DM', 7, 860.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '09:00:00', '13:00:00', 'Neuro-oncologist with advanced treatment expertise.', 4.3),
(17, 22, 3, 'Neurologist', 'MBBS, MD', 11, 920.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Stroke specialist and neurocritical care expert.', 4.7),
(18, 23, 3, 'Neurologist', 'MBBS', 5, 800.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '15:00:00', 'Pediatric neurologist specializing in developmental disorders.', 4.2),

-- ================= ORTHOPEDICS (4) =================
(19, 24, 4, 'Orthopedic', 'MBBS, MS', 9, 700.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '10:00:00', '14:00:00', 'Joint replacement and sports medicine specialist.', 4.4),
(20, 25, 4, 'Orthopedic', 'MBBS, MS', 11, 750.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'Spine surgery and orthopedic trauma expert.', 4.7),
(21, 26, 4, 'Orthopedic', 'MBBS, MS', 8, 720.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '16:00:00', 'Pediatric orthopedic surgeon.', 4.5),
(22, 27, 4, 'Orthopedic', 'MBBS, DNB', 10, 730.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Hand and upper extremity specialist.', 4.6),
(23, 28, 4, 'Orthopedic', 'MBBS', 6, 680.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '15:00:00', 'Foot and ankle surgery specialist.', 4.2),
(24, 29, 4, 'Orthopedic', 'MBBS, MS', 7, 710.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Sports medicine and arthroscopy expert.', 4.3),

-- ================= PEDIATRICS (5) =================
(25, 30, 5, 'Pediatrician', 'MBBS, MD', 7, 600.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'General pediatrician with vaccination expertise.', 4.7),
(26, 31, 5, 'Pediatrician', 'MBBS, DCH', 5, 550.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '10:00:00', '15:00:00', 'Neonatal and newborn care specialist.', 4.3),
(27, 32, 5, 'Pediatrician', 'MBBS, MD', 9, 620.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '16:00:00', 'Pediatric endocrinologist and growth specialist.', 4.6),
(28, 33, 5, 'Pediatrician', 'MBBS', 6, 580.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '09:00:00', '13:00:00', 'Pediatric infectious disease specialist.', 4.2),
(29, 34, 5, 'Pediatrician', 'MBBS, MD', 8, 610.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Developmental pediatrics and behavioral specialist.', 4.4),
(30, 35, 5, 'Pediatrician', 'MBBS, DCH', 10, 640.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Pediatric cardiology and critical care expert.', 4.5),

-- ================= DERMATOLOGY (6) =================
(31, 36, 6, 'Dermatologist', 'MBBS, MD', 6, 550.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Cosmetic dermatology and skin cancer specialist.', 4.3),
(32, 37, 6, 'Dermatologist', 'MBBS, DDVL', 8, 600.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '16:00:00', 'Pediatric dermatologist and allergy specialist.', 4.5),
(33, 38, 6, 'Dermatologist', 'MBBS, MD', 10, 620.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Hair and scalp disorders specialist.', 4.6),
(34, 39, 6, 'Dermatologist', 'MBBS', 7, 500.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Acne and scar treatment specialist.', 4.2),
(35, 40, 6, 'Dermatologist', 'MBBS', 5, 480.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '15:00:00', 'Dermatopathology and skin biopsy expert.', 4.1),
(36, 41, 6, 'Dermatologist', 'MBBS, MD', 9, 610.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '13:00:00', '17:00:00', 'Laser therapy and aesthetic dermatology specialist.', 4.4),

-- ================= GYNECOLOGY (7) =================
(37, 42, 7, 'Gynecologist', 'MBBS, MS', 11, 750.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Obstetrics and high-risk pregnancy specialist.', 4.6),
(38, 43, 7, 'Gynecologist', 'MBBS, DGO', 8, 700.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Infertility and reproductive medicine expert.', 4.4),
(39, 44, 7, 'Gynecologist', 'MBBS, MS', 10, 780.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '15:00:00', 'Gynecologic oncology and cancer specialist.', 4.7),
(40, 45, 7, 'Gynecologist', 'MBBS', 6, 650.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '14:00:00', '18:00:00', 'Adolescent gynecology and menstrual disorders.', 4.3),
(41, 46, 7, 'Gynecologist', 'MBBS, DNB', 9, 720.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '10:00:00', '14:00:00', 'Urogynecology and pelvic floor specialist.', 4.5),
(42, 47, 7, 'Gynecologist', 'MBBS', 7, 680.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'Laparoscopic surgery and minimally invasive procedures.', 4.2),

-- ================= ENT (8) =================
(43, 48, 8, 'ENT Specialist', 'MBBS, MS', 8, 500.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '15:00:00', 'Otology and hearing disorders specialist.', 4.2),
(44, 49, 8, 'ENT Specialist', 'MBBS, MS', 9, 550.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Rhinoplasty and nasal surgery expert.', 4.4),
(45, 50, 8, 'ENT Specialist', 'MBBS', 6, 480.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Pediatric ENT and speech therapy.', 4.1),
(46, 51, 8, 'ENT Specialist', 'MBBS, DNB', 10, 600.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Head and neck oncology specialist.', 4.5),
(47, 52, 8, 'ENT Specialist', 'MBBS', 7, 520.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '16:00:00', 'Voice disorders and laryngology expert.', 4.3),
(48, 53, 8, 'ENT Specialist', 'MBBS, MS', 11, 620.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'Facial plastic surgery and reconstructive specialist.', 4.6),

-- ================= OPHTHALMOLOGY (9) =================
(49, 54, 9, 'Ophthalmologist', 'MBBS, MS', 10, 650.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Cataract and refractive surgery specialist.', 4.5),
(50, 55, 9, 'Ophthalmologist', 'MBBS, DO', 8, 600.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '10:00:00', '14:00:00', 'Retina and vitreous specialist.', 4.3),
(51, 56, 9, 'Ophthalmologist', 'MBBS', 7, 580.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '15:00:00', 'Glaucoma specialist and intraocular pressure management.', 4.2),
(52, 57, 9, 'Ophthalmologist', 'MBBS, MS', 9, 620.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '14:00:00', '18:00:00', 'Pediatric ophthalmology and strabismus correction.', 4.4),
(53, 58, 9, 'Ophthalmologist', 'MBBS, MS', 11, 700.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '09:00:00', '13:00:00', 'Cornea and external eye diseases specialist.', 4.6),
(54, 59, 9, 'Ophthalmologist', 'MBBS', 6, 560.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '10:00:00', '14:00:00', 'Neuro-ophthalmology and visual pathway disorders.', 4.1),

-- ================= PSYCHIATRY (10) =================
(55, 60, 10, 'Psychiatrist', 'MBBS, MD', 13, 850.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '15:00:00', '19:00:00', 'Clinical psychiatry and psychotherapy specialist.', 4.7),
(56, 61, 10, 'Psychiatrist', 'MBBS, MD', 9, 800.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '10:00:00', '14:00:00', 'Child and adolescent psychiatry expert.', 4.5),
(57, 62, 10, 'Psychiatrist', 'MBBS', 8, 780.0, 'Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', '11:00:00', '16:00:00', 'Addiction psychiatry and rehabilitation.', 4.4),
(58, 63, 10, 'Psychiatrist', 'MBBS', 7, 750.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '14:00:00', '18:00:00', 'Geriatric psychiatry and dementia care.', 4.3),
(59, 64, 10, 'Psychiatrist', 'MBBS, MD', 11, 820.0, 'Monday,Tuesday,Wednesday,Thursday,Friday', '09:00:00', '13:00:00', 'Forensic psychiatry and legal consultation.', 4.6),
(60, 65, 10, 'Psychiatrist', 'MBBS', 6, 770.0, 'Monday,Tuesday,Wednesday,Thursday,Friday,Saturday', '11:00:00', '15:00:00', 'Community mental health and counseling.', 4.2);

INSERT IGNORE INTO patients (id, user_id, date_of_birth, gender, blood_group, address, medical_history) VALUES 
(1, 4, '1990-01-01', 'Male', 'O+', '123 Main St, City', 'No major past illness'),
(2, 5, '1995-05-15', 'Female', 'A+', '456 Oak Avenue, City', 'Asthma');

INSERT IGNORE INTO appointments (id, patient_id, doctor_id, appointment_date, time_slot, status, symptoms, notes) VALUES 
(1, 1, 1, CURRENT_DATE(), '09:30:00', 'CONFIRMED', 'Chest pain', 'Please review previous ECG'),
(2, 2, 2, CURRENT_DATE() + INTERVAL 1 DAY, '11:00:00', 'PENDING', 'Migraine', '');

INSERT IGNORE INTO prescriptions (id, appointment_id, doctor_id, patient_id, diagnosis, medicines, instructions, issued_at) VALUES 
(1, 1, 1, 1, 'Mild Angina', 'Aspirin 75mg once daily', 'Avoid strenuous exercise, follow up in 2 weeks', NOW());
