package com.Blogging.BloggingProject;

import com.Blogging.BloggingProject.service.EmailService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class BloggingProjectApplicationTests {

	@Autowired
	private DataSource dataSource;

	@Test
	void contextLoads() {
	}

	@MockitoBean
	private EmailService emailService;

	@Test
	void usesCorrectTestDatabase() throws SQLException {

		try (Connection connection = dataSource.getConnection()) {

			assertEquals(
					"bloggingproject_test",
					connection.getCatalog()
			);

			System.out.println(
					"Connected database: " + connection.getCatalog()
			);
		}
	}
}