-- Liaqaty shared starter data
-- Safe to run on every application startup: duplicate primary keys are ignored.
-- User accounts, workout logs, user achievements and award history are intentionally excluded.

-- Roles required by SecurityConfig and UserService.
INSERT INTO roles (name)
SELECT 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_USER');

INSERT INTO roles (name)
SELECT 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN');

-- Achievement catalog (copied from the current database export).
INSERT INTO achievements (achievement_id, achievement_code, achievement_name, description, icon, points)
VALUES
(1,'JOIN','Join Badge','Welcome to Liaqaty!','join.png',20),
(2,'BEGINNER','New Beginner','Complete every 3 consecutive workout days.','beginner.png',20),
(3,'GOING_STRONG','Going Strong','Complete every 10 consecutive workout days.','strong.png',20),
(4,'HAPPY_PROGRESS','Happy Progress','Reach your first 40 workout minutes.','progress.png',20),
(5,'MILESTONE','Milestone','Earn a badge for every additional 40 workout minutes.','milestone.png',20)
ON DUPLICATE KEY UPDATE achievement_id = achievement_id;

-- Exercise catalog: 18 workouts + 8 warm-ups (copied from current database export).
INSERT INTO exercises
(exercise_id, exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`, exercise_category)
VALUES
(1,'Overhead Press','Builds shoulder strength.','Dumbbells','Intermediate','Press the weights overhead.',12,3,'60 sec','Workout'),
(2,'Upright Row','Targets the shoulder muscles.','Dumbbells','Intermediate','Pull the weights upward.',12,3,'60 sec','Workout'),
(3,'Front Raise','Strengthens the front shoulders.','Dumbbells','Beginner','Raise the weights in front.',12,3,'45 sec','Workout'),
(4,'Barbell Curl','Strengthens the biceps.','Barbell','Beginner','Curl the barbell upward.',12,3,'45 sec','Workout'),
(5,'Tricep Pushdown','Targets the triceps.','Cable Machine','Beginner','Push the cable downward.',12,3,'45 sec','Workout'),
(6,'Assisted Triceps Dip','Strengthens the triceps.','Assisted Dip Machine','Intermediate','Lower and raise your body.',10,3,'60 sec','Workout'),
(7,'Incline Bench Press','Targets the upper chest.','Barbell','Intermediate','Press the bar upward.',10,3,'60 sec','Workout'),
(8,'Flat Bench Press','Builds chest strength.','Barbell/Dumbbells','Intermediate','Lower and press the weight.',10,3,'60 sec','Workout'),
(9,'Pec Deck','Targets the chest muscles.','Pec Deck Machine','Beginner','Bring the handles together.',12,3,'45 sec','Workout'),
(10,'Plank','Strengthens the core.','None','Beginner','Hold a straight body position.',1,3,'30 sec','Workout'),
(11,'Crunches','Targets the abdominal muscles.','None','Beginner','Lift your shoulders off the floor.',20,3,'30 sec','Workout'),
(12,'Hanging Leg Raises','Strengthens the lower abs.','Pull-up Bar','Advanced','Raise your legs while hanging.',10,3,'60 sec','Workout'),
(13,'Lat Pulldown','Strengthens the back.','Cable Machine','Beginner','Pull the bar toward your chest.',12,3,'45 sec','Workout'),
(14,'Pull-Up','Builds upper body strength.','Pull-up Bar','Advanced','Pull your body upward.',8,3,'60 sec','Workout'),
(15,'Barbell Row','Targets the back muscles.','Barbell','Intermediate','Pull the bar toward your torso.',10,3,'60 sec','Workout'),
(16,'Squats','Strengthens the lower body.','Barbell/Dumbbells','Intermediate','Bend your knees and lower your hips.',12,3,'60 sec','Workout'),
(17,'Leg Press','Targets the leg muscles.','Leg Press Machine','Beginner','Push the platform away.',12,3,'60 sec','Workout'),
(18,'Lunges','Strengthens the legs.','None','Beginner','Step forward and bend both knees.',10,3,'45 sec','Workout'),
(19,'March','A light warm-up movement.','None','Beginner','March in place.',30,1,'None','Warm-up'),
(20,'Stretch Jacks','Warms up the whole body.','None','Beginner','Move your arms and legs outward and inward.',30,1,'None','Warm-up'),
(21,'Marching Step','Increases body movement.','None','Beginner','Step in place while moving your arms.',30,1,'None','Warm-up'),
(22,'Standing Toe Touches','Warms up the legs and back.','None','Beginner','Reach toward your toes while standing.',30,1,'None','Warm-up'),
(23,'Arm Circles','Warms up the shoulder joints.','None','Beginner','Rotate your arms in circles.',30,1,'None','Warm-up'),
(24,'Lunges','Warms up the leg muscles.','None','Beginner','Perform controlled alternating lunges.',30,1,'None','Warm-up'),
(25,'Lateral Lunges','Warms up the inner thighs.','None','Beginner','Step sideways and bend one knee.',30,1,'None','Warm-up'),
(26,'Cross Jacks','Increases heart rate.','None','Beginner','Jump while crossing your arms and legs.',30,1,'None','Warm-up')
ON DUPLICATE KEY UPDATE exercise_id = exercise_id;

-- Workout catalog (copied from current database export).
INSERT INTO workouts (workout_id, workout_name, workout_type, duration, difficulty_level)
VALUES
(1,'Overhead Press','Workout',5,'Intermediate'),
(2,'Upright Row','Workout',5,'Intermediate'),
(3,'Front Raise','Workout',5,'Beginner'),
(4,'Barbell Curl','Workout',5,'Beginner'),
(5,'Tricep Pushdown','Workout',5,'Beginner'),
(6,'Assisted Triceps Dip','Workout',5,'Intermediate'),
(7,'Incline Bench Press','Workout',5,'Intermediate'),
(8,'Flat Bench Press','Workout',5,'Intermediate'),
(9,'Pec Deck','Workout',5,'Beginner'),
(10,'Plank','Workout',1,'Beginner'),
(11,'Crunches','Workout',2,'Beginner'),
(12,'Hanging Leg Raises','Workout',3,'Advanced'),
(13,'Lat Pulldown','Workout',5,'Beginner'),
(14,'Pull-Up','Workout',5,'Advanced'),
(15,'Barbell Row','Workout',5,'Intermediate'),
(16,'Squats','Workout',5,'Intermediate'),
(17,'Leg Press','Workout',5,'Beginner'),
(18,'Lunges','Workout',5,'Beginner'),
(19,'March','Warm-up',1,'Beginner'),
(20,'Stretch Jacks','Warm-up',1,'Beginner'),
(21,'Marching Step','Warm-up',1,'Beginner'),
(22,'Standing Toe Touches','Warm-up',1,'Beginner'),
(23,'Arm Circles','Warm-up',1,'Beginner'),
(24,'Lunges','Warm-up',1,'Beginner'),
(25,'Lateral Lunges','Warm-up',1,'Beginner'),
(26,'Cross Jacks','Warm-up',1,'Beginner')
ON DUPLICATE KEY UPDATE workout_id = workout_id;
