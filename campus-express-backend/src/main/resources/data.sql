INSERT INTO app_user (id, username, email, password, status, created_at)
SELECT 'user_system_admin', 'admin', 'admin@campus.test', 'campusadmin123', 'active', '2026-04-09 11:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE id = 'user_system_admin'
);

INSERT INTO app_user (id, username, email, password, status, created_at)
SELECT 'user_demo_xiaoming', 'xiaoming', 'xiaoming@campus.test', 'campus123', 'active', '2026-04-09 11:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE id = 'user_demo_xiaoming'
);

INSERT INTO app_user (id, username, email, password, status, created_at)
SELECT 'user_demo_xiaohong', 'xiaohong', 'xiaohong@campus.test', 'campus123', 'active', '2026-04-09 11:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE id = 'user_demo_xiaohong'
);

INSERT INTO task (
    id, title, pickup_location, pickup_code, delivery_location, contact, deadline, reward,
    description, status, publisher_id, publisher_name, assignee_id, assignee_name,
    created_at, updated_at, completed_at
)
SELECT
    'task_open_library', '图书馆门口顺路代取', '东区菜鸟驿站 3 号架', 'XM3286', '图书馆北门自习区',
    '微信：xm-campus', '2026-04-09 18:00:00', 6,
    '今天下午上课前想拿到快递，文件袋不重。', 'open',
    'user_demo_xiaoming', 'xiaoming', NULL, NULL,
    '2026-04-09 12:00:00', '2026-04-09 12:00:00', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM task WHERE id = 'task_open_library'
);

INSERT INTO task (
    id, title, pickup_location, pickup_code, delivery_location, contact, deadline, reward,
    description, status, publisher_id, publisher_name, assignee_id, assignee_name,
    created_at, updated_at, completed_at
)
SELECT
    'task_claimed_dorm', '宿舍楼下急需取件', '南门丰巢柜 A12', 'NH5512', '5 号宿舍楼一层大厅',
    '电话：13800008888', '2026-04-09 20:00:00', 8,
    '箱子比较轻，晚上 8 点前送到即可。', 'claimed',
    'user_demo_xiaohong', 'xiaohong', 'user_demo_xiaoming', 'xiaoming',
    '2026-04-09 10:00:00', '2026-04-09 14:00:00', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM task WHERE id = 'task_claimed_dorm'
);

INSERT INTO task (
    id, title, pickup_location, pickup_code, delivery_location, contact, deadline, reward,
    description, status, publisher_id, publisher_name, assignee_id, assignee_name,
    created_at, updated_at, completed_at
)
SELECT
    'task_completed_lab', '实验楼资料包配送', '西区快递服务中心', 'LAB904', '创新实验楼 402',
    'QQ：123456789', '2026-04-09 08:00:00', 10,
    '已经送达，作为完成流程示例保留。', 'completed',
    'user_demo_xiaohong', 'xiaohong', 'user_demo_xiaoming', 'xiaoming',
    '2026-04-08 12:00:00', '2026-04-09 08:00:00', '2026-04-09 08:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM task WHERE id = 'task_completed_lab'
);

INSERT INTO app_notification (id, content, publish_at, created_by_id, created_by_name)
SELECT
    'notice_welcome',
    '欢迎使用校园快递代取平台，发布任务前请确认取件地点和送达地点填写完整。',
    '2026-04-09 16:00:00',
    'user_system_admin',
    'admin'
WHERE NOT EXISTS (
    SELECT 1 FROM app_notification WHERE id = 'notice_welcome'
);

INSERT INTO app_notification (id, content, publish_at, created_by_id, created_by_name)
SELECT
    'notice_records',
    '任务完成后可在“我的任务”中继续查看历史记录，请及时关注平台通知。',
    '2026-04-09 18:30:00',
    'user_system_admin',
    'admin'
WHERE NOT EXISTS (
    SELECT 1 FROM app_notification WHERE id = 'notice_records'
);

INSERT INTO faq_entry (id, question, answer, created_at)
SELECT
    'faq_1',
    '发布后多久会有人接单？',
    '这和时间段、点位位置以及任务描述清晰度有关。中午和傍晚通常更容易被顺路接取。',
    '2026-04-09 12:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM faq_entry WHERE id = 'faq_1'
);

INSERT INTO faq_entry (id, question, answer, created_at)
SELECT
    'faq_2',
    '我发布错了任务怎么办？',
    '如果任务还处于待接取状态，你可以在“我的任务”或任务详情页直接删除这条任务。',
    '2026-04-09 13:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM faq_entry WHERE id = 'faq_2'
);

INSERT INTO faq_entry (id, question, answer, created_at)
SELECT
    'faq_3',
    '任务完成后为什么还保留记录？',
    '已完成任务会保留在历史记录里，方便发布者和接单者后续查看信息和互助轨迹。',
    '2026-04-09 14:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM faq_entry WHERE id = 'faq_3'
);

INSERT INTO faq_entry (id, question, answer, created_at)
SELECT
    'faq_4',
    '为什么一定要填写取件码？',
    '取件码是线下取件的关键字段，补全后可以减少来回确认，也能提高接单效率。',
    '2026-04-09 15:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM faq_entry WHERE id = 'faq_4'
);

INSERT INTO feedback_issue (
    id, content, created_by_id, created_by_name, created_at, status,
    reply, replied_at, replied_by_id, replied_by_name, added_to_faq
)
SELECT
    'feedback_pending_1',
    '如果后续可以支持按宿舍楼筛选任务，会更方便找顺路单。',
    'user_demo_xiaoming',
    'xiaoming',
    '2026-04-09 17:20:00',
    'pending',
    NULL,
    NULL,
    NULL,
    NULL,
    0
WHERE NOT EXISTS (
    SELECT 1 FROM feedback_issue WHERE id = 'feedback_pending_1'
);

INSERT INTO feedback_issue (
    id, content, created_by_id, created_by_name, created_at, status,
    reply, replied_at, replied_by_id, replied_by_name, added_to_faq
)
SELECT
    'feedback_resolved_1',
    '能不能在任务详情里更明显地展示取件码？',
    'user_demo_xiaohong',
    'xiaohong',
    '2026-04-09 12:40:00',
    'resolved',
    '已经在任务信息区域加入取件码字段展示，后续也会继续优化视觉层级。',
    '2026-04-09 12:53:00',
    'user_system_admin',
    'admin',
    1
WHERE NOT EXISTS (
    SELECT 1 FROM feedback_issue WHERE id = 'feedback_resolved_1'
);
