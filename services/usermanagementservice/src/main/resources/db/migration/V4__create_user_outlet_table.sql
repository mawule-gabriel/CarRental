CREATE TABLE IF NOT EXISTS user_outlet (
    userid BIGINT NOT NULL,
    outletid BIGINT NOT NULL,
    PRIMARY KEY (userid, outletid),
    CONSTRAINT fk_user_outlet_user FOREIGN KEY (userid) REFERENCES users(userid),
    CONSTRAINT fk_user_outlet_outlet FOREIGN KEY (outletid) REFERENCES outlet(outletid)
);

CREATE INDEX IF NOT EXISTS idx_user_outlet_userid ON user_outlet(userid);
CREATE INDEX IF NOT EXISTS idx_user_outlet_outletid ON user_outlet(outletid);