package kz.university.spring.service;

import kz.university.spring.model.User;
import kz.university.spring.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final Clock clock;

    public UserManagementService(
            UserRepository userRepository,
            Clock clock) {

        this.userRepository = userRepository;
        this.clock = clock;
    }

    public void registerUser(String username) {

        User user = new User(
                0,
                username,
                LocalDateTime.now(clock).toString()
        );

        userRepository.save(user);

        System.out.println(
                "Registration completed: " + username
        );
    }
}
