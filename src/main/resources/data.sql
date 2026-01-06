-- Shows data (5 shows)
-- Show 1: 레미제라블 1회차 (조조) - 2026-12-25 10:00
INSERT INTO shows (id, title, round, date, time, early_bird_discount, vip_price, r_price, s_price, a_price)
VALUES (1, '레미제라블', 1, '2026-12-25', '10:00:00', true, 150000, 120000, 90000, 60000);

-- Show 2: 레미제라블 2회차 (마티네) - 2026-12-25 14:00
INSERT INTO shows (id, title, round, date, time, early_bird_discount, vip_price, r_price, s_price, a_price)
VALUES (2, '레미제라블', 2, '2026-12-25', '14:00:00', false, 150000, 120000, 90000, 60000);

-- Show 3: 레미제라블 3회차 (소야) - 2026-12-25 19:00
INSERT INTO shows (id, title, round, date, time, early_bird_discount, vip_price, r_price, s_price, a_price)
VALUES (3, '레미제라블', 3, '2026-12-25', '19:00:00', false, 150000, 120000, 90000, 60000);

-- Show 4: 오페라의 유령 1회차 (조조) - 2026-12-25 11:00
INSERT INTO shows (id, title, round, date, time, early_bird_discount, vip_price, r_price, s_price, a_price)
VALUES (4, '오페라의 유령', 1, '2026-12-25', '11:00:00', true, 170000, 140000, 110000, 80000);

-- Show 5: 오페라의 유령 2회차 (소야) - 2026-12-25 17:00
INSERT INTO shows (id, title, round, date, time, early_bird_discount, vip_price, r_price, s_price, a_price)
VALUES (5, '오페라의 유령', 2, '2026-12-25', '17:00:00', false, 170000, 140000, 110000, 80000);

-- Seats data for Show ID 1 only (400 seats: 20 rows x 20 columns)
-- Rows 1-3: VIP (60 seats)
-- Rows 4-8: R (100 seats)
-- Rows 9-14: S (120 seats)
-- Rows 15-20: A (120 seats)
-- Columns 19-20: COUPLE seats, others: REGULAR seats

-- Row 1 (VIP)
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (1, 1, 1, 1, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (2, 1, 1, 2, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (3, 1, 1, 3, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (4, 1, 1, 4, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (5, 1, 1, 5, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (6, 1, 1, 6, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (7, 1, 1, 7, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (8, 1, 1, 8, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (9, 1, 1, 9, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (10, 1, 1, 10, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (11, 1, 1, 11, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (12, 1, 1, 12, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (13, 1, 1, 13, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (14, 1, 1, 14, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (15, 1, 1, 15, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (16, 1, 1, 16, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (17, 1, 1, 17, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (18, 1, 1, 18, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (19, 1, 1, 19, 'VIP', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (20, 1, 1, 20, 'VIP', 'COUPLE', 'AVAILABLE');

-- Row 2 (VIP)
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (21, 1, 2, 1, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (22, 1, 2, 2, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (23, 1, 2, 3, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (24, 1, 2, 4, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (25, 1, 2, 5, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (26, 1, 2, 6, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (27, 1, 2, 7, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (28, 1, 2, 8, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (29, 1, 2, 9, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (30, 1, 2, 10, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (31, 1, 2, 11, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (32, 1, 2, 12, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (33, 1, 2, 13, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (34, 1, 2, 14, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (35, 1, 2, 15, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (36, 1, 2, 16, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (37, 1, 2, 17, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (38, 1, 2, 18, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (39, 1, 2, 19, 'VIP', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (40, 1, 2, 20, 'VIP', 'COUPLE', 'AVAILABLE');

-- Row 3 (VIP)
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (41, 1, 3, 1, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (42, 1, 3, 2, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (43, 1, 3, 3, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (44, 1, 3, 4, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (45, 1, 3, 5, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (46, 1, 3, 6, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (47, 1, 3, 7, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (48, 1, 3, 8, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (49, 1, 3, 9, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (50, 1, 3, 10, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (51, 1, 3, 11, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (52, 1, 3, 12, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (53, 1, 3, 13, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (54, 1, 3, 14, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (55, 1, 3, 15, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (56, 1, 3, 16, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (57, 1, 3, 17, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (58, 1, 3, 18, 'VIP', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (59, 1, 3, 19, 'VIP', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (60, 1, 3, 20, 'VIP', 'COUPLE', 'AVAILABLE');

-- Rows 4-8 (R grade) - 100 seats
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (61, 1, 4, 1, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (62, 1, 4, 2, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (63, 1, 4, 3, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (64, 1, 4, 4, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (65, 1, 4, 5, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (66, 1, 4, 6, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (67, 1, 4, 7, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (68, 1, 4, 8, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (69, 1, 4, 9, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (70, 1, 4, 10, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (71, 1, 4, 11, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (72, 1, 4, 12, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (73, 1, 4, 13, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (74, 1, 4, 14, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (75, 1, 4, 15, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (76, 1, 4, 16, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (77, 1, 4, 17, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (78, 1, 4, 18, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (79, 1, 4, 19, 'R', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (80, 1, 4, 20, 'R', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (81, 1, 5, 1, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (82, 1, 5, 2, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (83, 1, 5, 3, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (84, 1, 5, 4, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (85, 1, 5, 5, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (86, 1, 5, 6, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (87, 1, 5, 7, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (88, 1, 5, 8, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (89, 1, 5, 9, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (90, 1, 5, 10, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (91, 1, 5, 11, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (92, 1, 5, 12, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (93, 1, 5, 13, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (94, 1, 5, 14, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (95, 1, 5, 15, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (96, 1, 5, 16, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (97, 1, 5, 17, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (98, 1, 5, 18, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (99, 1, 5, 19, 'R', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (100, 1, 5, 20, 'R', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (101, 1, 6, 1, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (102, 1, 6, 2, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (103, 1, 6, 3, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (104, 1, 6, 4, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (105, 1, 6, 5, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (106, 1, 6, 6, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (107, 1, 6, 7, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (108, 1, 6, 8, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (109, 1, 6, 9, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (110, 1, 6, 10, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (111, 1, 6, 11, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (112, 1, 6, 12, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (113, 1, 6, 13, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (114, 1, 6, 14, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (115, 1, 6, 15, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (116, 1, 6, 16, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (117, 1, 6, 17, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (118, 1, 6, 18, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (119, 1, 6, 19, 'R', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (120, 1, 6, 20, 'R', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (121, 1, 7, 1, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (122, 1, 7, 2, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (123, 1, 7, 3, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (124, 1, 7, 4, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (125, 1, 7, 5, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (126, 1, 7, 6, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (127, 1, 7, 7, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (128, 1, 7, 8, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (129, 1, 7, 9, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (130, 1, 7, 10, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (131, 1, 7, 11, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (132, 1, 7, 12, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (133, 1, 7, 13, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (134, 1, 7, 14, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (135, 1, 7, 15, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (136, 1, 7, 16, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (137, 1, 7, 17, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (138, 1, 7, 18, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (139, 1, 7, 19, 'R', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (140, 1, 7, 20, 'R', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (141, 1, 8, 1, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (142, 1, 8, 2, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (143, 1, 8, 3, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (144, 1, 8, 4, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (145, 1, 8, 5, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (146, 1, 8, 6, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (147, 1, 8, 7, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (148, 1, 8, 8, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (149, 1, 8, 9, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (150, 1, 8, 10, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (151, 1, 8, 11, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (152, 1, 8, 12, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (153, 1, 8, 13, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (154, 1, 8, 14, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (155, 1, 8, 15, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (156, 1, 8, 16, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (157, 1, 8, 17, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (158, 1, 8, 18, 'R', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (159, 1, 8, 19, 'R', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (160, 1, 8, 20, 'R', 'COUPLE', 'AVAILABLE');

-- Rows 9-14 (S grade) - 120 seats
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (161, 1, 9, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (162, 1, 9, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (163, 1, 9, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (164, 1, 9, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (165, 1, 9, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (166, 1, 9, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (167, 1, 9, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (168, 1, 9, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (169, 1, 9, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (170, 1, 9, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (171, 1, 9, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (172, 1, 9, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (173, 1, 9, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (174, 1, 9, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (175, 1, 9, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (176, 1, 9, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (177, 1, 9, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (178, 1, 9, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (179, 1, 9, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (180, 1, 9, 20, 'S', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (181, 1, 10, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (182, 1, 10, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (183, 1, 10, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (184, 1, 10, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (185, 1, 10, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (186, 1, 10, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (187, 1, 10, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (188, 1, 10, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (189, 1, 10, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (190, 1, 10, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (191, 1, 10, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (192, 1, 10, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (193, 1, 10, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (194, 1, 10, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (195, 1, 10, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (196, 1, 10, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (197, 1, 10, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (198, 1, 10, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (199, 1, 10, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (200, 1, 10, 20, 'S', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (201, 1, 11, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (202, 1, 11, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (203, 1, 11, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (204, 1, 11, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (205, 1, 11, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (206, 1, 11, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (207, 1, 11, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (208, 1, 11, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (209, 1, 11, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (210, 1, 11, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (211, 1, 11, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (212, 1, 11, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (213, 1, 11, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (214, 1, 11, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (215, 1, 11, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (216, 1, 11, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (217, 1, 11, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (218, 1, 11, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (219, 1, 11, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (220, 1, 11, 20, 'S', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (221, 1, 12, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (222, 1, 12, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (223, 1, 12, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (224, 1, 12, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (225, 1, 12, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (226, 1, 12, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (227, 1, 12, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (228, 1, 12, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (229, 1, 12, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (230, 1, 12, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (231, 1, 12, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (232, 1, 12, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (233, 1, 12, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (234, 1, 12, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (235, 1, 12, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (236, 1, 12, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (237, 1, 12, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (238, 1, 12, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (239, 1, 12, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (240, 1, 12, 20, 'S', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (241, 1, 13, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (242, 1, 13, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (243, 1, 13, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (244, 1, 13, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (245, 1, 13, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (246, 1, 13, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (247, 1, 13, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (248, 1, 13, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (249, 1, 13, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (250, 1, 13, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (251, 1, 13, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (252, 1, 13, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (253, 1, 13, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (254, 1, 13, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (255, 1, 13, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (256, 1, 13, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (257, 1, 13, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (258, 1, 13, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (259, 1, 13, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (260, 1, 13, 20, 'S', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (261, 1, 14, 1, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (262, 1, 14, 2, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (263, 1, 14, 3, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (264, 1, 14, 4, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (265, 1, 14, 5, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (266, 1, 14, 6, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (267, 1, 14, 7, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (268, 1, 14, 8, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (269, 1, 14, 9, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (270, 1, 14, 10, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (271, 1, 14, 11, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (272, 1, 14, 12, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (273, 1, 14, 13, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (274, 1, 14, 14, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (275, 1, 14, 15, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (276, 1, 14, 16, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (277, 1, 14, 17, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (278, 1, 14, 18, 'S', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (279, 1, 14, 19, 'S', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (280, 1, 14, 20, 'S', 'COUPLE', 'AVAILABLE');

-- Rows 15-20 (A grade) - 120 seats
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (281, 1, 15, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (282, 1, 15, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (283, 1, 15, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (284, 1, 15, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (285, 1, 15, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (286, 1, 15, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (287, 1, 15, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (288, 1, 15, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (289, 1, 15, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (290, 1, 15, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (291, 1, 15, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (292, 1, 15, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (293, 1, 15, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (294, 1, 15, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (295, 1, 15, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (296, 1, 15, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (297, 1, 15, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (298, 1, 15, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (299, 1, 15, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (300, 1, 15, 20, 'A', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (301, 1, 16, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (302, 1, 16, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (303, 1, 16, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (304, 1, 16, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (305, 1, 16, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (306, 1, 16, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (307, 1, 16, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (308, 1, 16, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (309, 1, 16, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (310, 1, 16, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (311, 1, 16, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (312, 1, 16, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (313, 1, 16, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (314, 1, 16, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (315, 1, 16, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (316, 1, 16, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (317, 1, 16, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (318, 1, 16, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (319, 1, 16, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (320, 1, 16, 20, 'A', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (321, 1, 17, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (322, 1, 17, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (323, 1, 17, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (324, 1, 17, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (325, 1, 17, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (326, 1, 17, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (327, 1, 17, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (328, 1, 17, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (329, 1, 17, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (330, 1, 17, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (331, 1, 17, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (332, 1, 17, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (333, 1, 17, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (334, 1, 17, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (335, 1, 17, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (336, 1, 17, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (337, 1, 17, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (338, 1, 17, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (339, 1, 17, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (340, 1, 17, 20, 'A', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (341, 1, 18, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (342, 1, 18, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (343, 1, 18, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (344, 1, 18, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (345, 1, 18, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (346, 1, 18, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (347, 1, 18, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (348, 1, 18, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (349, 1, 18, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (350, 1, 18, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (351, 1, 18, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (352, 1, 18, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (353, 1, 18, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (354, 1, 18, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (355, 1, 18, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (356, 1, 18, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (357, 1, 18, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (358, 1, 18, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (359, 1, 18, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (360, 1, 18, 20, 'A', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (361, 1, 19, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (362, 1, 19, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (363, 1, 19, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (364, 1, 19, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (365, 1, 19, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (366, 1, 19, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (367, 1, 19, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (368, 1, 19, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (369, 1, 19, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (370, 1, 19, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (371, 1, 19, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (372, 1, 19, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (373, 1, 19, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (374, 1, 19, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (375, 1, 19, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (376, 1, 19, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (377, 1, 19, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (378, 1, 19, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (379, 1, 19, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (380, 1, 19, 20, 'A', 'COUPLE', 'AVAILABLE');

INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (381, 1, 20, 1, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (382, 1, 20, 2, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (383, 1, 20, 3, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (384, 1, 20, 4, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (385, 1, 20, 5, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (386, 1, 20, 6, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (387, 1, 20, 7, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (388, 1, 20, 8, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (389, 1, 20, 9, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (390, 1, 20, 10, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (391, 1, 20, 11, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (392, 1, 20, 12, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (393, 1, 20, 13, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (394, 1, 20, 14, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (395, 1, 20, 15, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (396, 1, 20, 16, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (397, 1, 20, 17, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (398, 1, 20, 18, 'A', 'REGULAR', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (399, 1, 20, 19, 'A', 'COUPLE', 'AVAILABLE');
INSERT INTO seat (id, show_id, seat_row, seat_column, grade, type, status) VALUES (400, 1, 20, 20, 'A', 'COUPLE', 'AVAILABLE');

-- Initialize version column for optimistic locking
UPDATE seat SET version = 0 WHERE version IS NULL;
