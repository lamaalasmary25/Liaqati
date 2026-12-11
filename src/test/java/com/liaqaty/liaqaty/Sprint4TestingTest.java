package com.liaqaty.liaqaty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.liaqaty.liaqaty.DTO.AchievementSummary;
import com.liaqaty.liaqaty.DTO.CalorieDTO;
import com.liaqaty.liaqaty.entity.Role;
import com.liaqaty.liaqaty.entity.User;
import com.liaqaty.liaqaty.entity.Workout;
import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.repository.RoleRepository;
import com.liaqaty.liaqaty.repository.UserRepository;
import com.liaqaty.liaqaty.repository.WorkoutLogRepository;
import com.liaqaty.liaqaty.repository.WorkoutRepository;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.CalorieService;
import com.liaqaty.liaqaty.service.ProgressService;
import com.liaqaty.liaqaty.service.UserService;
import com.liaqaty.liaqaty.service.WorkoutService;

import jakarta.servlet.ServletException;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class Sprint4TestingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Workout saveWorkout(String name, String type) {
        Workout w = new Workout();
        w.setWorkoutName(name);
        w.setWorkoutType(type);
        w.setDuration(30);
        w.setDifficultyLevel("Beginner");
        return workoutRepository.save(w);
    }

    private void register(String email, String password, String age, String weight, String height)
            throws Exception {
        mockMvc.perform(post("/register/save")
                .param("name", "Sprint4 Tester")
                .param("email", email)
                .param("password", password)
                .param("age", age)
                .param("weight", weight)
                .param("height", height));
    }
    private MockHttpSession registerAndLogin(String email) throws Exception {
        register(email, "StrongPass123", "21", "58.5", "165.0");
        MvcResult login = mockMvc.perform(post("/login")
                .param("email", email)
                .param("password", "StrongPass123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }

    private WorkoutLog logOf(String workoutType, int duration) {
        Workout w = new Workout();
        w.setWorkoutName("x");
        w.setWorkoutType(workoutType);
        WorkoutLog log = new WorkoutLog();
        log.setWorkout(w);
        log.setDurationMinutes(duration);
        log.setCompletionDate(LocalDateTime.now());
        return log;
    }

    private UserService userServiceWithMocks(UserRepository users, RoleRepository roles) {
        return new UserService(users, roles, new BCryptPasswordEncoder());
    }

    private User validUser(String email) {
        User u = new User();
        u.setName("Unit Tester");
        u.setEmail(email);
        u.setPassword("Secret123");
        u.setAge(20);
        u.setWeight(new BigDecimal("60"));
        u.setHeight(new BigDecimal("165"));
        return u;
    }

    // ==================================================================
    // 7.1 UNIT TESTING (no database, no Spring)
    // ==================================================================

    @Test
    @DisplayName("7.1 CalorieService - male estimate uses Mifflin-St Jeor and rounds")
    void unit_calorieService_maleEstimate() {
        CalorieDTO dto = new CalorieDTO();
        dto.setAge(25);
        dto.setGender("male");
        dto.setWeight(70);
        dto.setHeight(175);
        dto.setActivityLevel(1.5);

        // BMR = 10*70 + 6.25*175 - 5*25 + 5 = 1673.75 ; x 1.5 = 2510.625 -> 2511
        CalorieDTO result = new CalorieService().calculateCalories(dto);

        assertEquals(2511, result.getEstimatedCalories());
    }

    @Test
    @DisplayName("7.1 CalorieService - female estimate")
    void unit_calorieService_femaleEstimate() {
        CalorieDTO dto = new CalorieDTO();
        dto.setAge(21);
        dto.setGender("Female"); // case-insensitive
        dto.setWeight(60);
        dto.setHeight(165);
        dto.setActivityLevel(1.2);

        // BMR = 600 + 1031.25 - 105 - 161 = 1365.25 ; x 1.2 = 1638.3 -> 1638
        assertEquals(1638, new CalorieService().calculateCalories(dto).getEstimatedCalories());
    }

    @Test
    @DisplayName("7.1 ProgressService - streak counts consecutive days ending today")
    void unit_progressService_streakConsecutiveDays() {
        ProgressService service = new ProgressService(mock(WorkoutLogRepository.class));
        LocalDate today = LocalDate.of(2026, 12, 11);

        Set<LocalDate> days = Set.of(today, today.minusDays(1), today.minusDays(2));

        assertEquals(3, service.calculateStreak(days, today));
    }

    @Test
    @DisplayName("7.1 ProgressService - streak is still alive if the last workout was yesterday")
    void unit_progressService_streakAliveIfLastWorkoutYesterday() {
        ProgressService service = new ProgressService(mock(WorkoutLogRepository.class));
        LocalDate today = LocalDate.of(2026, 12, 11);

        Set<LocalDate> days = Set.of(today.minusDays(1), today.minusDays(2));

        assertEquals(2, service.calculateStreak(days, today));
    }

    @Test
    @DisplayName("7.1 ProgressService - streak resets after a missed day, and for empty/null input")
    void unit_progressService_streakResets() {
        ProgressService service = new ProgressService(mock(WorkoutLogRepository.class));
        LocalDate today = LocalDate.of(2026, 12, 11);

        assertEquals(0, service.calculateStreak(Set.of(today.minusDays(2)), today));
        assertEquals(1, service.calculateStreak(Set.of(today, today.minusDays(2)), today)); // gap
        assertEquals(0, service.calculateStreak(Set.of(), today));
        assertEquals(0, service.calculateStreak(null, today));
    }

    @Test
    @DisplayName("7.1 ProgressService - badge and points rules (20 points per badge)")
    void unit_progressService_achievementRules() {
        ProgressService service = new ProgressService(mock(WorkoutLogRepository.class));

        // Brand-new user: only the Join badge.
        AchievementSummary fresh = service.calculateAchievements(0, 0, true);
        assertEquals(1, fresh.earnedBadges());
        assertEquals(20, fresh.totalPoints());

        // 39 minutes, 2-day streak: still only Join.
        assertEquals(1, service.calculateAchievements(39, 2, true).earnedBadges());

        // Exactly 40 minutes: Join + Happy Progress.
        AchievementSummary forty = service.calculateAchievements(40, 0, true);
        assertEquals(2, forty.earnedBadges());
        assertEquals(40, forty.totalPoints());

        // 85 min, 10-day streak: Join 1 + Doing Great 3 + Going Strong 1
        // + Happy Progress 1 + Milestone (85-40)/40 = 1  => 7 badges, 140 points.
        AchievementSummary big = service.calculateAchievements(85, 10, true);
        assertEquals(7, big.earnedBadges());
        assertEquals(140, big.totalPoints());

        // Not registered: no Join badge.
        assertEquals(0, service.calculateAchievements(0, 0, false).earnedBadges());
    }

    @Test
    @DisplayName("7.1 ProgressService - total minutes convert warm-up seconds to minutes")
    void unit_progressService_totalMinutesWarmupConversion() {
        WorkoutLogRepository repo = mock(WorkoutLogRepository.class);
        when(repo.findByUser_UserIdOrderByCompletionDateDesc(1))
                .thenReturn(List.of(logOf("Cardio", 30), logOf("Warm-up", 120)));
        ProgressService service = new ProgressService(repo);

        // 30 + 120/60 = 32
        assertEquals(32, service.getTotalMinutes(1));
        assertEquals(8, service.getRemainingMinutes(1));      // 40 - 32
        assertEquals(80, service.getMilestoneProgress(1));    // 32/40 = 80%
    }

    @Test
    @DisplayName("7.1 ProgressService - remaining minutes is 40 right after a milestone")
    void unit_progressService_remainingMinutesAtExactMilestone() {
        WorkoutLogRepository repo = mock(WorkoutLogRepository.class);
        when(repo.findByUser_UserIdOrderByCompletionDateDesc(1))
                .thenReturn(List.of(logOf("Strength", 40)));
        ProgressService service = new ProgressService(repo);

        assertEquals(40, service.getRemainingMinutes(1));
        assertEquals(0, service.getMilestoneProgress(1));
    }

    @Test
    @DisplayName("7.1 WorkoutService - saves a log with the right user, workout and duration")
    void unit_workoutService_savesLog() {
        WorkoutRepository workouts = mock(WorkoutRepository.class);
        WorkoutLogRepository logs = mock(WorkoutLogRepository.class);
        UserRepository users = mock(UserRepository.class);

        User user = new User();
        Workout workout = new Workout();
        when(users.findById(1)).thenReturn(Optional.of(user));
        when(workouts.findById(5)).thenReturn(Optional.of(workout));
        when(logs.save(any(WorkoutLog.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime logTime = LocalDateTime.of(2026, 12, 10, 18, 0);
        WorkoutLog saved = new WorkoutService(workouts, logs, users).saveWorkoutLog(1, 5, 35, logTime);

        assertEquals(user, saved.getUser());
        assertEquals(workout, saved.getWorkout());
        assertEquals(35, saved.getDurationMinutes());
        assertEquals(logTime, saved.getCompletionDate());
    }

    @Test
    @DisplayName("7.1 UserService - password is encrypted and ROLE_USER assigned")
    void unit_userService_encryptsPasswordAndAssignsRole() {
        UserRepository users = mock(UserRepository.class);
        RoleRepository roles = mock(RoleRepository.class);
        when(users.findByEmail("new@liaqaty.com")).thenReturn(null);
        when(roles.findByName("ROLE_USER")).thenReturn(Optional.of(new Role("ROLE_USER")));

        User user = validUser("new@liaqaty.com");
        userServiceWithMocks(users, roles).saveUser(user);

        assertNotEquals("Secret123", user.getPassword());
        assertTrue(new BCryptPasswordEncoder().matches("Secret123", user.getPassword()));
        assertEquals(1, user.getRoles().size());
        verify(users).save(user);
    }

    @Test
    @DisplayName("7.1 UserService - loadUserByUsername returns the stored credentials")
    void unit_userService_loadUserByUsername() {
        UserRepository users = mock(UserRepository.class);
        RoleRepository roles = mock(RoleRepository.class);
        User stored = validUser("known@liaqaty.com");
        stored.setPassword("hashed-value");
        stored.setRoles(List.of(new Role("ROLE_USER")));
        when(users.findByEmail("known@liaqaty.com")).thenReturn(stored);

        UserDetails details = userServiceWithMocks(users, roles).loadUserByUsername("known@liaqaty.com");

        assertEquals("known@liaqaty.com", details.getUsername());
        assertEquals("hashed-value", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    // ==================================================================
    // 7.2 INTEGRATION TESTING (controller + service + repository + MySQL)
    // ==================================================================

    @Test
    @DisplayName("7.2 Three consecutive days of workouts update minutes, streak badges and points")
    void integration_threeDayStreakUpdatesProgressPage() throws Exception {
        Workout workout = saveWorkout("Sprint4 Run", "Cardio");
        MockHttpSession session = registerAndLogin("streak.s4@liaqaty.com");

        for (int daysAgo = 2; daysAgo >= 0; daysAgo--) {
            mockMvc.perform(post("/api/diary")
                    .session(session)
                    .param("workoutId", String.valueOf(workout.getWorkoutId()))
                    .param("durationMinutes", "30")
                    .param("date", LocalDate.now().minusDays(daysAgo).toString())
                    .param("time", "07:30"))
                    .andExpect(status().isOk());
        }

        // 90 minutes total. Badges: Join 1 + Doing Great 1 (3-day streak)
        // + Happy Progress 1 + Milestone (90-40)/40 = 1  => 4 badges, 80 points.
        mockMvc.perform(get("/progress").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("progress"))
                .andExpect(model().attribute("totalMinutes", 90))
                .andExpect(model().attribute("currentStreak", 3))
                .andExpect(model().attribute("earnedBadges", 4))
                .andExpect(model().attribute("totalPoints", 80));
    }

    

    @Test
    @DisplayName("7.2 Registered password is stored hashed in the database")
    void integration_passwordStoredHashed() throws Exception {
        register("hash.s4@liaqaty.com", "PlainText123", "22", "60", "170");

        User stored = userRepository.findByEmail("hash.s4@liaqaty.com");
        assertNotNull(stored);
        assertNotEquals("PlainText123", stored.getPassword());
        assertTrue(passwordEncoder.matches("PlainText123", stored.getPassword()));
    }

    @Test
    @DisplayName("7.2 Progress page for a new user starts at zero with the Join badge")
    void integration_newUserProgress() throws Exception {
        MockHttpSession session = registerAndLogin("fresh.s4@liaqaty.com");

        mockMvc.perform(get("/progress").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalMinutes", 0))
                .andExpect(model().attribute("earnedBadges", 1))
                .andExpect(model().attribute("totalPoints", 20));
    }

    // ==================================================================
    // 7.3 API TESTING
    // ==================================================================

    @Test
    @DisplayName("7.3 GET /api/workouts requires login")
    void api_workoutsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/workouts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("7.3 GET /api/workouts returns a JSON array for a logged-in user")
    void api_workoutsReturnsJsonArray() throws Exception {
        saveWorkout("Sprint4 Listed Workout", "Cardio");
        MockHttpSession session = registerAndLogin("list.s4@liaqaty.com");

        mockMvc.perform(get("/api/workouts").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.workoutName == 'Sprint4 Listed Workout')]").exists());
    }

    @Test
    @DisplayName("7.3 POST /api/diary returns the saved log")
    void api_diaryPostReturnsSavedLog() throws Exception {
        Workout workout = saveWorkout("Sprint4 Yoga", "Flexibility");
        MockHttpSession session = registerAndLogin("diary.s4@liaqaty.com");

        mockMvc.perform(post("/api/diary")
                .session(session)
                .param("workoutId", String.valueOf(workout.getWorkoutId()))
                .param("durationMinutes", "25")
                .param("date", "2026-12-10")
                .param("time", "19:15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMinutes").value(25))
                .andExpect(jsonPath("$.logId").exists());
    }

    
    @Test
    @DisplayName("7.3 POST /api/diary must not expose the user's password hash")
    void api_diaryResponseDoesNotLeakPassword() throws Exception {
        Workout workout = saveWorkout("Sprint4 Leak Check", "Cardio");
        MockHttpSession session = registerAndLogin("leak.s4@liaqaty.com");

        MvcResult result = mockMvc.perform(post("/api/diary")
                .session(session)
                .param("workoutId", String.valueOf(workout.getWorkoutId()))
                .param("durationMinutes", "20")
                .param("date", "2026-12-10")
                .param("time", "10:00"))
                .andReturn();

        assertFalse(result.getResponse().getContentAsString().contains("\"password\""));
    }

    @Test
    @DisplayName("7.3 GET /api/progress returns totalMinutes as JSON")
    void api_progressReturnsJson() throws Exception {
        MockHttpSession session = registerAndLogin("prog.s4@liaqaty.com");

        mockMvc.perform(get("/api/progress").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMinutes").value(0));
    }

    @Test
    @DisplayName("7.3 GET /api/workouts/history/{id} - own history OK, another user's id is 403")
    void api_historyOwnVersusOtherUser() throws Exception {
        MockHttpSession session = registerAndLogin("hist.s4@liaqaty.com");
        Integer ownId = userRepository.findByEmail("hist.s4@liaqaty.com").getUserId();

        mockMvc.perform(get("/api/workouts/history/" + ownId).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/api/workouts/history/" + (ownId + 9999)).session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7.3 POST /api/calories/calculate returns the estimate")
    void api_calorieCalculateReturnsEstimate() throws Exception {
        MockHttpSession session = registerAndLogin("cal.s4@liaqaty.com");

        mockMvc.perform(post("/api/calories/calculate")
                .session(session)
                .contentType("application/json")
                .content("{\"age\":25,\"gender\":\"male\",\"weight\":70,\"height\":175,\"activityLevel\":1.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedCalories").value(2511.0));
    }

    // ==================================================================
    // 7.4 INPUT VALIDATION
    // ==================================================================

    @Test
    @DisplayName("7.4 Registration rejects age below 10")
    void validation_registrationRejectsAgeBelowTen() throws Exception {
        mockMvc.perform(post("/register/save")
                .param("name", "Kid").param("email", "kid.s4@liaqaty.com")
                .param("password", "Pass12345").param("age", "9")
                .param("weight", "40").param("height", "140"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errorMessage",
                        org.hamcrest.Matchers.containsString("Age cannot be less than 10")));

        assertEquals(null, userRepository.findByEmail("kid.s4@liaqaty.com"));
    }

    @Test
    @DisplayName("7.4 Registration rejects zero weight and zero height")
    void validation_registrationRejectsZeroWeightAndHeight() throws Exception {
        mockMvc.perform(post("/register/save")
                .param("name", "Zero").param("email", "zero.s4@liaqaty.com")
                .param("password", "Pass12345").param("age", "25")
                .param("weight", "0").param("height", "0"))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errorMessage",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("Weight must be greater than zero"),
                                org.hamcrest.Matchers.containsString("Height must be greater than zero"))));
    }

    @Test
    @DisplayName("7.4 Registration reports every problem at once, separated by ' | '")
    void validation_registrationCombinesErrors() throws Exception {
        mockMvc.perform(post("/register/save")
                .param("name", "Many").param("email", "many.s4@liaqaty.com")
                .param("password", "Pass12345").param("age", "5")
                .param("weight", "-3").param("height", "100"))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errorMessage",
                        org.hamcrest.Matchers.containsString(" | ")));
    }

    @Test
    @DisplayName("7.4 Registration rejects an email that is already registered")
    void validation_registrationRejectsDuplicateEmail() throws Exception {
        register("dup.s4@liaqaty.com", "Pass12345", "25", "60", "165");

        mockMvc.perform(post("/register/save")
                .param("name", "Dup Two").param("email", "dup.s4@liaqaty.com")
                .param("password", "Pass12345").param("age", "25")
                .param("weight", "60").param("height", "165"))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errorMessage",
                        org.hamcrest.Matchers.containsString("Email is already registered")));
    }

    @Test
    @DisplayName("7.4 Calorie calculator rejects under-18, non-positive values and unknown gender")
    void validation_calorieServiceRejectsInvalidInput() {
        CalorieService service = new CalorieService();

        CalorieDTO minor = new CalorieDTO();
        minor.setAge(17); minor.setGender("male");
        minor.setWeight(60); minor.setHeight(170); minor.setActivityLevel(1.2);
        assertThrows(IllegalArgumentException.class, () -> service.calculateCalories(minor));

        CalorieDTO zeroWeight = new CalorieDTO();
        zeroWeight.setAge(30); zeroWeight.setGender("male");
        zeroWeight.setWeight(0); zeroWeight.setHeight(170); zeroWeight.setActivityLevel(1.2);
        assertThrows(IllegalArgumentException.class, () -> service.calculateCalories(zeroWeight));

        CalorieDTO badGender = new CalorieDTO();
        badGender.setAge(30); badGender.setGender("other");
        badGender.setWeight(60); badGender.setHeight(170); badGender.setActivityLevel(1.2);
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> service.calculateCalories(badGender));
        assertEquals("Invalid gender.", ex.getMessage());
    }

    @Test
    @DisplayName("7.4 Diary rejects zero or null duration (service level)")
    void validation_diaryRejectsNonPositiveDuration() {
        WorkoutService service = new WorkoutService(
                mock(WorkoutRepository.class), mock(WorkoutLogRepository.class), mock(UserRepository.class));
        LocalDateTime now = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () -> service.saveWorkoutLog(1, 1, 0, now));
        assertThrows(IllegalArgumentException.class, () -> service.saveWorkoutLog(1, 1, -5, now));
        assertThrows(IllegalArgumentException.class, () -> service.saveWorkoutLog(1, 1, null, now));
    }

    @Test
    @DisplayName("7.4 Diary request with a missing or malformed parameter is rejected with 400")
    void validation_diaryRejectsMissingOrMalformedParameters() throws Exception {
        MockHttpSession session = registerAndLogin("param.s4@liaqaty.com");

        // missing workoutId
        mockMvc.perform(post("/api/diary").session(session)
                .param("durationMinutes", "20").param("date", "2026-12-10").param("time", "10:00"))
                .andExpect(status().isBadRequest());

        // malformed date
        mockMvc.perform(post("/api/diary").session(session)
                .param("workoutId", "1").param("durationMinutes", "20")
                .param("date", "not-a-date").param("time", "10:00"))
                .andExpect(status().isBadRequest());
    }

    // ==================================================================
    // 7.5 ERROR HANDLING
    // ==================================================================

    @Test
    @DisplayName("7.5 Protected pages redirect an anonymous visitor to the login page")
    void error_anonymousUserRedirectedToLogin() throws Exception {
        for (String url : new String[] { "/progress", "/history", "/workouts", "/api/progress" }) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    @DisplayName("7.5 Wrong password sends the user back to the login page with an error")
    void error_wrongPasswordRedirectsToLoginError() throws Exception {
        register("wrongpw.s4@liaqaty.com", "RightPass123", "25", "60", "165");

        mockMvc.perform(post("/login")
                .param("email", "wrongpw.s4@liaqaty.com")
                .param("password", "WrongPass999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("7.5 Unknown email fails login without revealing whether the email exists")
    void error_unknownEmailLoginFails() throws Exception {
        mockMvc.perform(post("/login")
                .param("email", "nobody.s4@liaqaty.com")
                .param("password", "Whatever123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                () -> userServiceWithMocks(mock(UserRepository.class), mock(RoleRepository.class))
                        .loadUserByUsername("nobody.s4@liaqaty.com"));
        assertEquals("Invalid email or password.", ex.getMessage());
    }

    @Test
    @DisplayName("7.5 A normal user cannot open admin pages (403)")
    void error_normalUserForbiddenFromAdminArea() throws Exception {
        MockHttpSession session = registerAndLogin("notadmin.s4@liaqaty.com");

        mockMvc.perform(get("/admin/dashboard").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7.5 An unknown URL returns 404 for a logged-in user")
    void error_unknownUrlReturns404() throws Exception {
        MockHttpSession session = registerAndLogin("notfound.s4@liaqaty.com");

        mockMvc.perform(get("/this-page-does-not-exist").session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("7.5 Diary with a workout id that does not exist fails with 'Workout not found'")
    void error_diaryWithUnknownWorkout() throws Exception {
        MockHttpSession session = registerAndLogin("noworkout.s4@liaqaty.com");

        // There is no @ControllerAdvice in the project, so the exception
        // escapes the controller (the browser would receive HTTP 500).
        ServletException ex = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/api/diary").session(session)
                        .param("workoutId", "999999")
                        .param("durationMinutes", "20")
                        .param("date", "2026-12-10")
                        .param("time", "10:00")));

        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
        assertTrue(ex.getCause().getMessage().contains("Workout not found"));
    }

    @Test
    @DisplayName("7.5 Calorie API with invalid data throws IllegalArgumentException (HTTP 500 today)")
    void error_calorieApiInvalidInput() throws Exception {
        MockHttpSession session = registerAndLogin("calbad.s4@liaqaty.com");

        ServletException ex = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/api/calories/calculate").session(session)
                        .contentType("application/json")
                        .content("{\"age\":15,\"gender\":\"male\",\"weight\":60,\"height\":170,\"activityLevel\":1.2}")));

        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    @DisplayName("7.5 Service layer reports missing user / workout clearly")
    void error_workoutServiceMissingEntities() {
        WorkoutRepository workouts = mock(WorkoutRepository.class);
        WorkoutLogRepository logs = mock(WorkoutLogRepository.class);
        UserRepository users = mock(UserRepository.class);
        WorkoutService service = new WorkoutService(workouts, logs, users);
        LocalDateTime now = LocalDateTime.now();

        // unknown user
        when(users.findById(42)).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> service.saveWorkoutLog(42, 1, 20, now));

        // known user, unknown workout
        when(users.findById(1)).thenReturn(Optional.of(new User()));
        when(workouts.findById(77)).thenReturn(Optional.empty());
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> service.saveWorkoutLog(1, 77, 20, now));
        assertTrue(ex.getMessage().contains("Workout not found"));

        verify(logs, never()).save(any(WorkoutLog.class));
    }

    @Test
    @DisplayName("7.5 AuthenticatedUserService fails clearly when nobody is logged in")
    void error_authenticatedUserServiceWithoutLogin() {
        SecurityContextHolder.clearContext();
        AuthenticatedUserService service = new AuthenticatedUserService(mock(UserRepository.class));

        IllegalStateException ex = assertThrows(IllegalStateException.class, service::getCurrentUserId);
        assertEquals("No authenticated user found", ex.getMessage());
    }

    @Test
    @DisplayName("7.5 AuthenticatedUserService fails if the logged-in email no longer exists")
    void error_authenticatedUserServiceUnknownEmail() {
        UserRepository users = mock(UserRepository.class);
        when(users.findByEmail("ghost@liaqaty.com")).thenReturn(null);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("ghost@liaqaty.com", "x", List.of()));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new AuthenticatedUserService(users).getCurrentUserId());
        assertEquals("Authenticated user not found", ex.getMessage());
    }
}
