package kz.university.spring;

import kz.university.spring.service.UserManagementService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringDependencyInjectionApplication
		implements CommandLineRunner {

	private final UserManagementService userService;

	public SpringDependencyInjectionApplication(
			UserManagementService userService) {
		this.userService = userService;
	}

	public static void main(String[] args) {
		SpringApplication.run(
				SpringDependencyInjectionApplication.class,
				args
		);
	}

	@Override
	public void run(String... args) {

		System.out.println("Starting user registration...");

		userService.registerUser("Alex");
		userService.registerUser("John");
		userService.registerUser("Michael");

		System.out.println("All operations completed!");
	}
}
