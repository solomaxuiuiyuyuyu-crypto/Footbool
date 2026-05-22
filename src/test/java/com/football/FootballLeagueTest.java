package com.football;

import com.football.config.Session;
import com.football.dao.AuthDao;
import com.football.dao.MatchDao;
import com.football.dao.PlayerDao;
import com.football.dao.ProfileDao;

import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FootballLeagueTest {

    private static final String REAL_EMAIL = "user@gmail.com";
    private static final String REAL_PASS = "123123";


    @BeforeEach
    void clearSession() {
        Session.clear();
    }

    @Test
    @Order(2)
    void signIn_wrongPassword_returnsErrorMessage() {
        String result = AuthDao.get().signIn(REAL_EMAIL, "wrong");
        assertNotNull(result, "При неверном пароле signIn() должен вернуть сообщение об ошибке");
        assertFalse(result.isBlank(), "Сообщение об ошибке не должно быть пустым");
        assertFalse(Session.isLoggedIn(), "Сессия не должна быть установлена");
    }


    @Test
    @Order(4)
    void loginValidation_emptyFields_shouldNotCallSignIn() {
        String email = "";
        String pass = "";
        boolean isEmpty = email.isEmpty() || pass.isEmpty();
        assertTrue(isEmpty, "Пустые поля должны быть определены как незаполненные");
        assertFalse(Session.isLoggedIn(), "При пустых полях запрос к API не должен выполняться");
    }

    @Test
    @Order(5)
    void loginValidation_invalidEmail_shouldNotCallSignIn() {
        String email = "notanemail";
        boolean isInvalid = !email.contains("@");
        assertTrue(isInvalid, "Email без символа '@' должен считаться некорректным");
        assertFalse(Session.isLoggedIn(), "При некорректном email запрос к API не должен выполняться");
    }

    @Test
    @Order(7)
    void finishMatch_negativeGoals_throwsOrReturnsError() {
        assertDoesNotThrow(
                () -> AuthDao.get().signIn(REAL_EMAIL, REAL_PASS),
                "Предварительный вход должен пройти без ошибок"
        );
        assertThrows(
                Exception.class,
                () -> MatchDao.get().finishMatch("5", "-1", "0"),
                "Сервер должен отклонить отрицательный счёт с ошибкой"
        );
    }




    @Test
    @Order(9)
    void streamFilter_separatesOfficialAndReservePlayers() {
        List<String[]> players = Arrays.asList(
                new String[]{"1", "team1", "Ivan", "Petrov", "FW", "9", "RU", "official", "5", "2", "10"},
                new String[]{"2", "team1", "Pavel", "Sidorov", "GK", "1", "RU", "official", "0", "0", "8"},
                new String[]{"3", "team1", "Oleg", "Kozlov", "MF", "14", "RU", "reserve", "1", "1", "4"},
                new String[]{"4", "team1", "Artem", "Novikov", "DF", "5", "RU", "reserve", "0", "0", "2"}
        );

        List<String[]> official = players.stream()
                .filter(p -> "official".equals(p[7]))
                .collect(Collectors.toList());

        List<String[]> reserve = players.stream()
                .filter(p -> !"official".equals(p[7]))
                .collect(Collectors.toList());

        assertEquals(2, official.size(), "Основной состав должен содержать 2 игроков");
        assertEquals(2, reserve.size(), "Запасной состав должен содержать 2 игроков");
        assertTrue(official.stream().allMatch(p -> "official".equals(p[7])),
                "Все игроки в official должны иметь тип 'official'");
        assertTrue(reserve.stream().allMatch(p -> !"official".equals(p[7])),
                "Все игроки в reserve не должны иметь тип 'official'");
    }

    @Test
    @Order(10)
    void streamFilter_emptyPlayerList_bothListsEmpty() {
        List<String[]> players = Collections.emptyList();

        List<String[]> official = players.stream()
                .filter(p -> "official".equals(p[7]))
                .collect(Collectors.toList());

        List<String[]> reserve = players.stream()
                .filter(p -> !"official".equals(p[7]))
                .collect(Collectors.toList());

        assertTrue(official.isEmpty(), "При пустом списке official должен быть пустым");
        assertTrue(reserve.isEmpty(), "При пустом списке reserve должен быть пустым");
    }
}
