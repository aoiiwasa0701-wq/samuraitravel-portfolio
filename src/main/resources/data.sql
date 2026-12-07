-- Fictional portfolio fixtures. Accounts remain disabled until explicitly initialized.
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_GENERAL'), (2, 'ROLE_ADMIN');

INSERT IGNORE INTO users (id, name, furigana, postal_code, address, phone_number, email, password, role_id, enabled) VALUES
(1, 'デモ会員', 'デモカイイン', '000-0000', '架空県サンプル市デモ町1', '000-0000-0000', 'member@example.test', '', 1, FALSE),
(2, 'デモ管理者', 'デモカンリシャ', '000-0000', '架空県サンプル市デモ町2', '000-0000-0000', 'admin@example.test', '', 2, FALSE);

INSERT IGNORE INTO reservations (id, house_id, user_id, checkin_date, checkout_date, number_of_people, amount) VALUES
(1, 2, 1, '2025-01-10', '2025-01-11', 1, 6400);

INSERT IGNORE INTO faqs (id, question, answer) VALUES
(1, '宿泊先はどのように検索しますか？', '民宿一覧でキーワード、エリア、料金を指定できます。'),
(2, '予約履歴はどこで確認できますか？', 'ログイン後に予約一覧を開いてください。'),
(3, 'お気に入りはどこで追加できますか？', 'ログイン後に民宿の詳細画面から追加できます。');

INSERT IGNORE INTO reviews (id, house_id, user_id, score, content) VALUES
(1, 2, 1, 4, '画面表示を確認するための架空のレビューです。');

INSERT IGNORE INTO favorites (id, house_id, user_id) VALUES (1, 2, 1);
