package com.valek.service.progress;

import com.valek.domain.EnglishLevel;
import com.valek.domain.EnglishLevel;
import com.valek.model.User;
import com.valek.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Повышение уровня пользователя после успешно сданного экзамена.
 */
@Service
@RequiredArgsConstructor
public class UserLevelService {

    private final UserRepository userRepository;

    @Transactional
    public void upgradeAfterExam(User user, EnglishLevel examLevel) {
        if (user.upgradeLevelIfPassed(examLevel)) {
            userRepository.save(user);
        }
    }
}
