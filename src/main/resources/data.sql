
-- =====================================
-- 1. إضافة الصلاحيات
-- =====================================

INSERT INTO roles (name)
SELECT 'USER'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'USER'
);

INSERT INTO roles (name)
SELECT 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'ADMIN'
);


-- =====================================
-- 2. إضافة الإنجازات
-- =====================================

INSERT INTO achievements
(achievement_code, achievement_name, description, icon, points)
SELECT 'JOIN', 'Join Badge', 'Welcome to Liaqaty!', 'join.png', 20
WHERE NOT EXISTS (
    SELECT 1 FROM achievements WHERE achievement_code = 'JOIN'
);

INSERT INTO achievements
(achievement_code, achievement_name, description, icon, points)
SELECT 'BEGINNER', 'New Beginner',
'Complete every 3 consecutive workout days.', 'beginner.png', 20
WHERE NOT EXISTS (
    SELECT 1 FROM achievements WHERE achievement_code = 'BEGINNER'
);

INSERT INTO achievements
(achievement_code, achievement_name, description, icon, points)
SELECT 'GOING_STRONG', 'Going Strong',
'Complete every 10 consecutive workout days.', 'strong.png', 20
WHERE NOT EXISTS (
    SELECT 1 FROM achievements WHERE achievement_code = 'GOING_STRONG'
);

INSERT INTO achievements
(achievement_code, achievement_name, description, icon, points)
SELECT 'HAPPY_PROGRESS', 'Happy Progress',
'Reach your first 40 workout minutes.', 'progress.png', 20
WHERE NOT EXISTS (
    SELECT 1 FROM achievements WHERE achievement_code = 'HAPPY_PROGRESS'
);

INSERT INTO achievements
(achievement_code, achievement_name, description, icon, points)
SELECT 'MILESTONE', 'Milestone',
'Earn a badge for every additional 40 workout minutes.',
'milestone.png', 20
WHERE NOT EXISTS (
    SELECT 1 FROM achievements WHERE achievement_code = 'MILESTONE'
);


-- =====================================
-- 3. إضافة التمارين
-- =====================================

INSERT INTO exercises
(exercise_name, description, equipment_type,
 difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Overhead Press',
'A fundamental exercise for building shoulder strength and size with a strong emphasis on the front muscles.',
'Dumbbells', 'Intermediate',
'Stand with your feet shoulder-width apart. Hold dumbbells at shoulder level, press them overhead, then slowly lower them.',
10, 4, '100–120 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Overhead Press');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Upright Row',
'An exercise for targeting the lateral muscles and trapezius, helping to broaden the shoulders and strengthen the upper back.',
'Dumbbells', 'Intermediate',
'Hold dumbbells in front of your thighs. Pull them upward toward your chest with your elbows pointing outward, then lower slowly.',
10, 3, '60–90 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Upright Row');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Front Raise',
'An exercise that directly focuses on strengthening and defining the front shoulder muscle.',
'Dumbbells', 'Beginner',
'Hold dumbbells at your sides. Raise your arms straight in front of you to shoulder height, then lower slowly.',
12, 3, '60–90 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Front Raise');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Barbell Curl',
'A fundamental exercise for building biceps size and strength, helping to increase arm muscle mass.',
'Barbell', 'Beginner',
'Hold a barbell with your palms facing forward. Curl it toward your shoulders, then lower it slowly.',
10, 3, '60 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Barbell Curl');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Tricep Pushdown',
'An exercise targeting the triceps, helping to define and strengthen the back of the arm.',
'Cable Machine', 'Beginner',
'Stand facing the cable machine. Push the handle down until your arms are straight, then slowly return.',
10, 3, '60–100 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Tricep Pushdown');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Assisted Triceps Dip',
'A machine-assisted exercise to safely build triceps strength and size.',
'Assisted Dip Machine', 'Intermediate',
'Use the assisted dip machine. Lower your body by bending your elbows, then push yourself back up.',
10, 3, '60–100 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Assisted Triceps Dip');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Incline Bench Press',
'An exercise targeting the upper chest to build mass and strength.',
'Incline Bench or Barbell', 'Intermediate',
'Lie on an incline bench. Lower the barbell toward your upper chest, then press it upward.',
12, 3, '80–120 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Incline Bench Press');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Flat Bench Press',
'A fundamental exercise for building middle chest strength and size.',
'Flat Bench or Barbell', 'Beginner',
'Lie on a flat bench. Lower the barbell toward your chest, then press it upward until your arms are extended.',
12, 3, '80–120 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Flat Bench Press');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Pec Deck',
'A machine-based exercise to build the inner chest muscle.',
'Pec Deck Machine', 'Beginner',
'Sit on the pec deck machine. Bring the handles together in front of your chest, then slowly return.',
12, 3, '60–90 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Pec Deck');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Plank',
'A stability exercise to strengthen the core and improve balance. Hold for 60 seconds.',
'None', 'Beginner',
'Place your forearms on the floor and keep your body straight. Hold the position for 60 seconds.',
NULL, 3, '50 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Plank');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Crunches',
'An exercise focusing on strengthening the upper abs.',
'None', 'Beginner',
'Lie on your back with your knees bent. Lift your shoulders toward your knees, then slowly lower them.',
20, 2, '60 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Crunches');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Hanging Leg Raises',
'An exercise targeting the lower abs and increasing core strength.',
'Pull-up Bar', 'Advanced',
'Hang from a pull-up bar. Raise your legs toward your chest, then slowly lower them without swinging.',
15, 2, '30 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Hanging Leg Raises');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Lat Pulldown',
'An exercise to widen the lats and build upper back strength.',
'Cable Machine', 'Beginner',
'Sit at the cable machine and pull the bar down toward your upper chest. Slowly return it upward.',
10, 3, '60 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Lat Pulldown');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Pull-Up',
'A fundamental exercise to build strength and width in the upper back muscles.',
'Pull-up Bar', 'Advanced',
'Hang from a pull-up bar with your hands shoulder-width apart. Pull your body upward until your chin reaches the bar, then lower slowly.',
5, 3, '60 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Pull-Up');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Barbell Row',
'An exercise to increase mid-back thickness and build muscle mass.',
'Barbell', 'Intermediate',
'Bend forward slightly while holding a barbell. Pull it toward your waist, then lower it slowly.',
10, 2, '80–100 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Barbell Row');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Squats',
'A fundamental exercise for building lower body strength and size.',
'Barbell - Dumbbells', 'Beginner',
'Stand with your feet shoulder-width apart. Bend your knees and hips to lower your body, then push back up.',
10, 3, '80–100 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Squats');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Leg Press',
'A machine-based exercise to build leg muscle strength.',
'Leg Press Machine', 'Beginner',
'Sit on the leg press machine. Push the platform away by extending your legs, then slowly bend your knees.',
12, 3, '100 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Leg Press');

INSERT INTO exercises
(exercise_name, description, equipment_type, difficulty_level, instructions, reps, sets, `rest`)
SELECT
'Lunges',
'An exercise that enhances balance and targets the glutes and thighs.',
'Dumbbells - Bodyweight', 'Beginner',
'Stand upright and step forward with one leg. Bend both knees, then push back to the starting position. Repeat with the other leg.',
10, 1, '60 Seconds'
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE exercise_name = 'Lunges');


-- =====================================
-- 4. إضافة الخطط الرياضية
-- =====================================

INSERT INTO workouts (workout_name, workout_type, duration, difficulty_level)
SELECT 'Beginner Full Body', 'Full Body', 20, 'Beginner'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE workout_name = 'Beginner Full Body');

INSERT INTO workouts (workout_name, workout_type, duration, difficulty_level)
SELECT 'Home Cardio', 'Cardio', 15, 'Beginner'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE workout_name = 'Home Cardio');

INSERT INTO workouts (workout_name, workout_type, duration, difficulty_level)
SELECT 'Upper Body Workout', 'Strength', 25, 'Intermediate'
WHERE NOT EXISTS (SELECT 1 FROM workouts WHERE workout_name = 'Upper Body Workout');


-- =====================================
-- 5. ربط التمارين بالخطط
-- =====================================

-- Beginner Full Body
INSERT INTO workout_exercises (workout_id, exercise_id)
SELECT w.workout_id, e.exercise_id
FROM workouts w
JOIN exercises e ON e.exercise_name IN ('Squats', 'Plank', 'Lunges', 'Crunches')
WHERE w.workout_name = 'Beginner Full Body'
AND NOT EXISTS (
    SELECT 1 FROM workout_exercises we
    WHERE we.workout_id = w.workout_id
    AND we.exercise_id = e.exercise_id
);

-- Home Cardio
INSERT INTO workout_exercises (workout_id, exercise_id)
SELECT w.workout_id, e.exercise_id
FROM workouts w
JOIN exercises e ON e.exercise_name IN ('Squats', 'Lunges')
WHERE w.workout_name = 'Home Cardio'
AND NOT EXISTS (
    SELECT 1 FROM workout_exercises we
    WHERE we.workout_id = w.workout_id
    AND we.exercise_id = e.exercise_id
);

-- Upper Body Workout
INSERT INTO workout_exercises (workout_id, exercise_id)
SELECT w.workout_id, e.exercise_id
FROM workouts w
JOIN exercises e ON e.exercise_name IN (
    'Overhead Press', 'Upright Row', 'Front Raise',
    'Barbell Curl', 'Tricep Pushdown',
    'Incline Bench Press', 'Flat Bench Press',
    'Lat Pulldown', 'Barbell Row'
)
WHERE w.workout_name = 'Upper Body Workout'
AND NOT EXISTS (
    SELECT 1 FROM workout_exercises we
    WHERE we.workout_id = w.workout_id
    AND we.exercise_id = e.exercise_id
);
