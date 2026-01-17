package com.example.investment;

import com.example.investment.model.User;
import com.example.investment.repository.UserRepository;
import com.example.investment.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith; // За Mockito разширението
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension; // За Mockito разширението
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// Използваме MockitoExtension вместо SpringBootTest за истински Unit Test
// Това изолира теста от базата данни и Spring контекста
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    // @InjectMocks автоматично ще създаде инстанция на UserService
    // и ще "инжектира" горните мокове (userRepository и passwordEncoder) в нея
    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterUser() {
        // 1. Подготовка на данните (Arrange)
        User user = new User();
        user.setEmail("test@test.com");
        user.setPassword("password");
        user.setFullName("Test User");

        // Симулиране на поведението на зависимостите (Mocking)
        when(passwordEncoder.encode(any())).thenReturn("encodedPass");
        
        // Когато се извика save, върни обекта, който е подаден (симулация на успешно записване)
        // Тук използваме thenAnswer, за да върнем същия обект, който е подаден като аргумент
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        // 2. Действие (Act)
        User registeredUser = userService.registerUser(user);

        // 3. Проверка (Assert)
        assertNotNull(registeredUser);
        
        // Проверяваме дали началния баланс е сетнат на 0 (според последната промяна в логиката)
        assertEquals(BigDecimal.ZERO, registeredUser.getCashBalance()); 
        
        // Проверяваме дали паролата е била криптирана
        assertEquals("encodedPass", registeredUser.getPassword()); 
    }
}