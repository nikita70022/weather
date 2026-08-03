INSERT INTO users (login, password)
VALUES ('user1', '$2a$10$bzCcrfV0xoPhsuGsxlSCK.1PTYXz/7H4uQa4pvxZ01W5Zqpsmatla');

INSERT INTO sessions (id, user_id, expires_at)
VALUES ('21c01507-86b4-42ed-8ee2-68577e9fe187', 1, DATEADD(SECOND, -5, now()));
INSERT INTO sessions (id, user_id, expires_at)
VALUES ('21c01507-86b4-42ed-8ee2-68577e9fe181', 1, DATEADD(SECOND, -5, now()));