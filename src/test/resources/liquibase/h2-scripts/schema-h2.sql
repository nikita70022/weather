CREATE TABLE users
(
    id       INT AUTO_INCREMENT PRIMARY KEY,
    login    VARCHAR(128) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT users_login_unique UNIQUE (login)
);

CREATE INDEX users_login_lower_idx ON users (login);


CREATE TABLE locations
(
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(128) NOT NULL,
    latitude  DECIMAL(5, 2) NOT NULL,
    longitude DECIMAL(5, 2) NOT NULL
);

CREATE UNIQUE INDEX idx_locations_unique
    ON locations (name, latitude, longitude);


CREATE TABLE sessions
(
    id         UUID PRIMARY KEY,
    user_id    INT NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_sessions_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_sessions_user_id
    ON sessions(user_id);

CREATE INDEX idx_sessions_expires_at
    ON sessions(expires_at);


CREATE TABLE users_locations
(
    user_id     INT NOT NULL,
    location_id INT NOT NULL,

    PRIMARY KEY (user_id, location_id),

    CONSTRAINT fk_ul_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_ul_location
        FOREIGN KEY (location_id) REFERENCES locations(id)
);