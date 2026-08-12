package com.agileoracles.leave_portal_app;

import com.oracle.bmc.objectstorage.ObjectStorage;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {

		// ==========================
		// Test Database - H2
		// ==========================

		"spring.datasource.url=jdbc:h2:mem:leave_test_db",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",

		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",

		// ==========================
		// Test OCI configuration
		// ==========================

		"oci.bucket-name=test-bucket",
		"oci.config-file=test-config",
		"oci.profile=DEFAULT",
		"oci.object-prefix=App1-Mariya",

		// ==========================
		// Test Google OAuth
		// ==========================

		"spring.security.oauth2.client.registration.google.client-id=test-client-id",
		"spring.security.oauth2.client.registration.google.client-secret=test-client-secret",

		// ==========================
		// Test DeepSeek configuration
		// ==========================

		"llm.api-key=test-api-key",
		"llm.base-url=http://localhost",
		"llm.model=test-model",
		"llm.job-delay=60000",

		// Do not run scheduled LLM jobs during Maven tests
		"spring.task.scheduling.enabled=false"
})
class LeavePortalAppApplicationTests {

	@MockitoBean
	private ObjectStorage objectStorage;

	@Test
	void contextLoads() {
	}
}