CREATE TABLE training (
                          id TEXT PRIMARY KEY NOT NULL,
                          date TEXT NOT NULL,
                          title TEXT,
                          notes TEXT
);

CREATE INDEX idx_training_date
    ON training(date);


CREATE TABLE exercise (
                          id TEXT PRIMARY KEY NOT NULL,
                          title TEXT NOT NULL,
                          description TEXT,
                          setup TEXT,
                          coaching TEXT,
                          duration_minutes INTEGER,
                          category TEXT NOT NULL
);

CREATE INDEX idx_exercise_title
    ON exercise(title);


CREATE TABLE training_exercise (
                                   training_id TEXT NOT NULL,
                                   exercise_id TEXT NOT NULL,
                                   position INTEGER NOT NULL,
                                   notes TEXT,

                                   PRIMARY KEY (training_id, exercise_id),

                                   FOREIGN KEY (training_id)
                                       REFERENCES training(id)
                                       ON DELETE CASCADE,

                                   FOREIGN KEY (exercise_id)
                                       REFERENCES exercise(id)
                                       ON DELETE CASCADE
);

CREATE INDEX idx_training_exercise_training
    ON training_exercise(training_id);

CREATE INDEX idx_training_exercise_exercise
    ON training_exercise(exercise_id);


CREATE TABLE tag (
                     id TEXT PRIMARY KEY NOT NULL,
                     name TEXT NOT NULL UNIQUE
);

CREATE TABLE exercise_tag (
                              exercise_id TEXT NOT NULL,
                              tag_id TEXT NOT NULL,

                              PRIMARY KEY (exercise_id, tag_id),

                              FOREIGN KEY (exercise_id)
                                  REFERENCES exercise(id)
                                  ON DELETE CASCADE,

                              FOREIGN KEY (tag_id)
                                  REFERENCES tag(id)
                                  ON DELETE CASCADE
);