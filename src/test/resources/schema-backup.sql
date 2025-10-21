CREATE TABLE users (
	id BIGINT auto_increment PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    role VARCHAR(50) DEFAULT 'PLAYER',
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT current_timestamp,
    updated_at DATETIME DEFAULT current_timestamp ON UPDATE current_timestamp
);

CREATE TABLE competitions(
	id BIGINT auto_increment PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    start_date DATETIME,
    end_date DATETIME,
    created_at DATETIME DEFAULT current_timestamp,
    updated_at DATETIME DEFAULT current_timestamp ON UPDATE current_timestamp
);

CREATE TABLE matches (
	id BIGINT auto_increment PRIMARY KEY,
    competition_id BIGINT NOT NULL,
    round_number INT NOT NULL,
    player_one_id BIGINT NOT NULL,
    player_two_id BIGINT NOT NULL,
    winner_id BIGINT,
    status VARCHAR(50) NOT NULL,
    score_player_one INT,
    score_player_two INT,
    match_date_time DATETIME,
    created_at DATETIME DEFAULT current_timestamp,
    updated_at DATETIME DEFAULT current_timestamp ON UPDATE current_timestamp,

    FOREIGN KEY (competition_id) REFERENCES competitions(id),
    FOREIGN KEY (player_one_id) REFERENCES users(id),
    FOREIGN KEY (player_two_id) REFERENCES users(id),
    FOREIGN KEY (winner_id) REFERENCES users(id)
);