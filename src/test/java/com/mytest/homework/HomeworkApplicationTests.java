package com.mytest.homework;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import com.mytest.homework.messaging.BetMessageProducer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class HomeworkApplicationTests {

	@MockBean
	private KafkaTemplate<String, String> kafkaTemplate;

	@MockBean
	private BetMessageProducer betMessageProducer;

	@Test
	void contextLoads() {
	}
}
