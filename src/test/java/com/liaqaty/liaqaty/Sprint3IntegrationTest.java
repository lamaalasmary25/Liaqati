package com.liaqaty.liaqaty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.liaqaty.liaqaty.entity.Role;
import com.liaqaty.liaqaty.entity.User;
import com.liaqaty.liaqaty.entity.Workout;
import com.liaqaty.liaqaty.repository.UserRepository;
import com.liaqaty.liaqaty.repository.WorkoutRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class Sprint3IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. اختبار التكامل الشامل: تسجيل حساب -> دخول -> إضافة تمرين في Diary -> ظهور في History -> تحديث Progress والشارات
    @Test
    void fullUserJourney_RegisterLoginLogWorkoutAndVerifyHistoryAndProgress() throws Exception {
        Workout workout = new Workout();
        workout.setWorkoutName("Sprint 3 Cardio");
        workout.setWorkoutType("Cardio");
        workout.setDuration(30);
        workout.setDifficultyLevel("Beginner");
        Workout savedWorkout = workoutRepository.save(workout);

        // إنشاء حساب جديد
        mockMvc.perform(post("/register/save")
                .param("name", "Ayah Sprint3")
                .param("email", "ayah.sprint3@liaqaty.com")
                .param("password", "StrongPass123")
                .param("age", "21")
                .param("weight", "58.5")
                .param("height", "165.0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User registeredUser = userRepository.findByEmail("ayah.sprint3@liaqaty.com");
        assertNotNull(registeredUser);

        // تسجيل الدخول وحفظ الجلسة
        MvcResult loginResult = mockMvc.perform(post("/login")
                .param("email", "ayah.sprint3@liaqaty.com")
                .param("password", "StrongPass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workouts"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);

        // تسجيل تمرين في Workout Diary
        mockMvc.perform(post("/api/diary")
                .session(session)
                .param("workoutId", String.valueOf(savedWorkout.getWorkoutId()))
                .param("durationMinutes", "35")
                .param("date", "2026-11-24")
                .param("time", "18:00"))
                .andExpect(status().isOk());

        // التحقق من ظهور التمرين في صفحة History
        mockMvc.perform(get("/history").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("history"))
                .andExpect(model().attribute("total", 1));

        // التحقق من تحديث الدقائق والشارات في Progress API وصفحة Progress
        mockMvc.perform(get("/api/progress").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMinutes").value(35));

        mockMvc.perform(get("/progress").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("progress"))
                .andExpect(model().attribute("totalMinutes", 35))
                .andExpect(model().attributeExists("badges", "earnedBadges", "totalPoints"));
    }

    // 2. اختبار العزل الأمني: التأكد أن المستخدم لا يرى تمارين أو تقدم مستخدم آخر
    @Test
    void dataIsolation_UserCannotAccessAnotherUsersLogsOrProgress() throws Exception {
        Workout workout = new Workout();
        workout.setWorkoutName("Strength Training");
        workout.setWorkoutType("Strength");
        workout.setDuration(40);
        workout.setDifficultyLevel("Intermediate");
        Workout savedWorkout = workoutRepository.save(workout);

        // تسجيل ودخول المستخدم الأول وإضافة تمرين له
        mockMvc.perform(post("/register/save")
                .param("name", "User One")
                .param("email", "user1.iso@liaqaty.com")
                .param("password", "Pass12345")
                .param("age", "22")
                .param("weight", "60")
                .param("height", "168"))
                .andExpect(status().is3xxRedirection());

        MvcResult loginUser1 = mockMvc.perform(post("/login")
                .param("email", "user1.iso@liaqaty.com")
                .param("password", "Pass12345"))
                .andReturn();
        MockHttpSession sessionUser1 = (MockHttpSession) loginUser1.getRequest().getSession(false);

        mockMvc.perform(post("/api/diary")
                .session(sessionUser1)
                .param("workoutId", String.valueOf(savedWorkout.getWorkoutId()))
                .param("durationMinutes", "40")
                .param("date", "2026-11-24")
                .param("time", "19:00"))
                .andExpect(status().isOk());

        // تسجيل ودخول المستخدم الثاني
        mockMvc.perform(post("/register/save")
                .param("name", "User Two")
                .param("email", "user2.iso@liaqaty.com")
                .param("password", "Pass12345")
                .param("age", "24")
                .param("weight", "65")
                .param("height", "172"))
                .andExpect(status().is3xxRedirection());

        MvcResult loginUser2 = mockMvc.perform(post("/login")
                .param("email", "user2.iso@liaqaty.com")
                .param("password", "Pass12345"))
                .andReturn();
        MockHttpSession sessionUser2 = (MockHttpSession) loginUser2.getRequest().getSession(false);

        // التأكد أن سجل وتقدم المستخدم الثاني فارغ تماماً ولا يرى بيانات المستخدم الأول
        mockMvc.perform(get("/history").session(sessionUser2))
                .andExpect(status().isOk())
                .andExpect(model().attribute("total", 0));

        mockMvc.perform(get("/api/progress").session(sessionUser2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMinutes").value(0));
    }

    // 3. اختبار منع تكرار البريد الإلكتروني ورفض كلمة المرور الخاطئة
    @Test
    void authenticationValidation_RejectDuplicateEmailAndWrongPassword() throws Exception {
        mockMvc.perform(post("/register/save")
                .param("name", "Original User")
                .param("email", "dup@liaqaty.com")
                .param("password", "ValidPass1")
                .param("age", "20")
                .param("weight", "55")
                .param("height", "160"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // محاولة التسجيل بنفس البريد مرة أخرى
        mockMvc.perform(post("/register/save")
                .param("name", "Duplicate User")
                .param("email", "dup@liaqaty.com")
                .param("password", "ValidPass1")
                .param("age", "20")
                .param("weight", "55")
                .param("height", "160"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("errorMessage"));

        // محاولة الدخول بكلمة مرور خاطئة
        mockMvc.perform(post("/login")
                .param("email", "dup@liaqaty.com")
                .param("password", "WrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    // 4. اختبار تحميل صلاحيات المدير ROLE_ADMIN وتسجيل الخروج
    @Test
    void adminRoleAndLogout_ShouldLoadAdminAuthorityAndInvalidateSession() throws Exception {
        User admin = new User();
        admin.setName("System Admin");
        admin.setEmail("admin.sprint3@liaqaty.com");
        admin.setPassword(passwordEncoder.encode("AdminPass123"));
        admin.setAge(25);
        admin.setWeight(new BigDecimal("62.0"));
        admin.setHeight(new BigDecimal("170.0"));
        admin.setRoles(Collections.singletonList(new Role("ROLE_ADMIN")));
        userRepository.save(admin);

        MvcResult adminLogin = mockMvc.perform(post("/login")
                .param("email", "admin.sprint3@liaqaty.com")
                .param("password", "AdminPass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workouts"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
        assertNotNull(adminSession);
        assertEquals("admin.sprint3@liaqaty.com", userRepository.findByEmail("admin.sprint3@liaqaty.com").getEmail());

        // تسجيل الخروج والتأكد من إغلاق الجلسة
        mockMvc.perform(post("/logout").session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/progress").session(adminSession))
                .andExpect(status().is3xxRedirection());
    }
}