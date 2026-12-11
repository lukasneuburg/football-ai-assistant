CREATE TABLE exercise_drawing (
                                  exercise_id TEXT PRIMARY KEY NOT NULL,
                                  drawing_json TEXT NOT NULL,
                                  FOREIGN KEY (exercise_id)
                                      REFERENCES exercise(id)
                                      ON DELETE CASCADE
);