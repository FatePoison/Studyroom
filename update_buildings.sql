USE yoyo_studyroom;

-- 教学楼A的教室 (id=1,2,3)
UPDATE study_room SET building='教学楼A', latitude=30.320268, longitude=120.392735 WHERE id=1;
UPDATE study_room SET building='教学楼A', latitude=30.320268, longitude=120.392735 WHERE id=2;
UPDATE study_room SET building='教学楼A', latitude=30.320268, longitude=120.392735 WHERE id=3;

-- 教学楼B的教室 (id=4,5)
UPDATE study_room SET building='教学楼B', latitude=30.320690, longitude=120.393294 WHERE id=4;
UPDATE study_room SET building='教学楼B', latitude=30.320690, longitude=120.393294 WHERE id=5;

-- 图书馆 (id=6,7)
UPDATE study_room SET building='图书馆', room_name='图书馆1楼', latitude=30.321788, longitude=120.394930 WHERE id=6;
UPDATE study_room SET building='图书馆', room_name='图书馆2楼', latitude=30.321788, longitude=120.394930 WHERE id=7;

-- 实验楼D改为教学楼D (id=8)
UPDATE study_room SET building='教学楼D', room_name='D101', latitude=30.321867, longitude=120.393211 WHERE id=8;

-- 新增教学楼C (需要先插入新记录)
INSERT INTO `study_room` (`room_name`, `building`, `campus`, `floor`, `capacity`, `has_ac`, `has_power`, `has_wifi`, `has_quiet_zone`, `latitude`, `longitude`) VALUES
('C101', '教学楼C', '下沙校区', 1, 100, 1, 1, 1, 1, 30.321306, 120.392586),
('C201', '教学楼C', '下沙校区', 2, 80, 1, 1, 1, 1, 30.321306, 120.392586)
ON DUPLICATE KEY UPDATE building='教学楼C';
