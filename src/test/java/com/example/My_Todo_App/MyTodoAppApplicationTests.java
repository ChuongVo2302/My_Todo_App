package com.example.My_Todo_App;

import java.util.TimeZone;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MyTodoAppApplicationTests {

	@BeforeAll
	static void setTimeZone() {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}
	
	@Test
	void contextLoads() {
	}

}
